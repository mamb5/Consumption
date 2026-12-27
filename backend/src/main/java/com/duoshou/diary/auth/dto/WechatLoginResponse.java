package com.duoshou.diary.auth.dto;

public class WechatLoginResponse {
    private final String openid;
    private final String accessToken;
    private final String refreshToken;
    private final long accessExpireSeconds;
    private final long refreshExpireSeconds;

    public WechatLoginResponse(String openid, String accessToken, String refreshToken,
                               long accessExpireSeconds, long refreshExpireSeconds) {
        this.openid = openid;
        this.accessToken = accessToken;
        this.refreshToken = refreshToken;
        this.accessExpireSeconds = accessExpireSeconds;
        this.refreshExpireSeconds = refreshExpireSeconds;
    }

    public String getOpenid() {
        return openid;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public String getRefreshToken() {
        return refreshToken;
    }

    public long getAccessExpireSeconds() {
        return accessExpireSeconds;
    }

    public long getRefreshExpireSeconds() {
        return refreshExpireSeconds;
    }
}
