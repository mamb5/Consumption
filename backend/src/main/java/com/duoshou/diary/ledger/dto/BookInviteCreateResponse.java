package com.duoshou.diary.ledger.dto;

public class BookInviteCreateResponse {
    private String code;
    private String expiresAt;

    public BookInviteCreateResponse(String code, String expiresAt) {
        this.code = code;
        this.expiresAt = expiresAt;
    }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getExpiresAt() { return expiresAt; }
    public void setExpiresAt(String expiresAt) { this.expiresAt = expiresAt; }
}
