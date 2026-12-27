package com.duoshou.diary.security;

import com.duoshou.diary.common.ApiResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class IdempotencyFilter extends OncePerRequestFilter {
    private static final long TTL_MS = 5 * 60_000L;
    private final Map<String, Long> seen = new ConcurrentHashMap<>();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String path = request.getRequestURI();
        if (path.startsWith("/auth")) {
            filterChain.doFilter(request, response);
            return;
        }
        String method = request.getMethod();
        if ("GET".equalsIgnoreCase(method) || "OPTIONS".equalsIgnoreCase(method)) {
            filterChain.doFilter(request, response);
            return;
        }
        String key = request.getHeader("Idempotency-Key");
        if (key == null || key.isBlank()) {
            writeError(response, 400, "缺少幂等键(Idempotency-Key)");
            return;
        }
        String composite = buildKey(request, method, path, key.trim());
        long now = Instant.now().toEpochMilli();
        cleanup(now);
        Long existing = seen.putIfAbsent(composite, now);
        if (existing != null && now - existing < TTL_MS) {
            writeError(response, 409, "重复请求，请勿重复提交");
            return;
        }
        filterChain.doFilter(request, response);
    }

    private String buildKey(HttpServletRequest request, String method, String path, String key) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String principal = auth != null && auth.getName() != null ? auth.getName() : request.getRemoteAddr();
        return principal + ":" + method + ":" + path + ":" + key;
    }

    private void cleanup(long now) {
        for (Map.Entry<String, Long> entry : seen.entrySet()) {
            if (now - entry.getValue() >= TTL_MS) {
                seen.remove(entry.getKey());
            }
        }
    }

    private void writeError(HttpServletResponse response, int code, String message) throws IOException {
        response.setStatus(code);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        ApiResponse<Object> body = ApiResponse.error(code, message);
        response.getWriter().write(objectMapper.writeValueAsString(body));
    }
}
