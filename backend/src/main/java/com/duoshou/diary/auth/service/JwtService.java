package com.duoshou.diary.auth.service;

/**
 * JWT token service contract.
 */
public interface JwtService {
    /**
     * Generate access token for given openid.
     */
    String generateAccessToken(String openid);

    /**
     * Generate refresh token for given openid.
     */
    String generateRefreshToken(String openid);

    /**
     * Access token expiration seconds.
     */
    long getAccessExpireSeconds();

    /**
     * Refresh token expiration seconds.
     */
    long getRefreshExpireSeconds();

    /**
     * Parse and validate token, return subject(openid).
     */
    String getSubjectFromToken(String token);
}
