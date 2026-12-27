package com.duoshou.diary.auth.service;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.security.Key;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@Service
public class JwtServiceImpl implements JwtService {
    @Value("${jwt.secret}")
    private String secret;
    @Value("${jwt.access-expire-seconds}")
    private long accessExpireSeconds;
    @Value("${jwt.refresh-expire-seconds}")
    private long refreshExpireSeconds;

    private Key key;

    @PostConstruct
    private void initKey() {
        this.key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
    }

    @Override
    public String generateAccessToken(String openid) {
        Instant now = Instant.now();
        return Jwts.builder()
                .setSubject(openid)
                .claim("roles", List.of("USER"))
                .setIssuedAt(Date.from(now))
                .setExpiration(Date.from(now.plusSeconds(accessExpireSeconds)))
                .signWith(key, SignatureAlgorithm.HS512)
                .compact();
    }

    @Override
    public String generateRefreshToken(String openid) {
        Instant now = Instant.now();
        return Jwts.builder()
                .setSubject(openid)
                .setId(UUID.randomUUID().toString())
                .setIssuedAt(Date.from(now))
                .setExpiration(Date.from(now.plusSeconds(refreshExpireSeconds)))
                .signWith(key, SignatureAlgorithm.HS512)
                .compact();
    }

    @Override
    public long getAccessExpireSeconds() {
        return accessExpireSeconds;
    }

    @Override
    public long getRefreshExpireSeconds() {
        return refreshExpireSeconds;
    }

    @Override
    public String getSubjectFromToken(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody()
                .getSubject();
    }
}
