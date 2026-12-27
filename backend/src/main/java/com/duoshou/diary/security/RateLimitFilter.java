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
public class RateLimitFilter extends OncePerRequestFilter {
    private static final long WINDOW_MS = 60_000L;
    private static final int LIMIT_GET = 120;
    private static final int LIMIT_MUTATION = 60;
    private final Map<String, Counter> counters = new ConcurrentHashMap<>();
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
        int limit = "GET".equalsIgnoreCase(method) ? LIMIT_GET : LIMIT_MUTATION;
        String key = buildKey(request, path, method);
        Counter counter = counters.computeIfAbsent(key, k -> new Counter());
        long now = Instant.now().toEpochMilli();
        synchronized (counter) {
            if (now - counter.windowStart >= WINDOW_MS) {
                counter.windowStart = now;
                counter.count = 0;
            }
            counter.count += 1;
            if (counter.count > limit) {
                writeError(response, 429, "请求过于频繁，请稍后再试");
                return;
            }
        }
        filterChain.doFilter(request, response);
    }

    private String buildKey(HttpServletRequest request, String path, String method) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String principal = auth != null && auth.getName() != null ? auth.getName() : request.getRemoteAddr();
        return principal + ":" + method + ":" + path;
    }

    private void writeError(HttpServletResponse response, int code, String message) throws IOException {
        response.setStatus(code);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        ApiResponse<Object> body = ApiResponse.error(code, message);
        response.getWriter().write(objectMapper.writeValueAsString(body));
    }

    private static class Counter {
        private long windowStart = Instant.now().toEpochMilli();
        private int count = 0;
    }
}
