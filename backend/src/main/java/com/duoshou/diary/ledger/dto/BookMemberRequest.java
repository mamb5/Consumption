package com.duoshou.diary.ledger.dto;

import jakarta.validation.constraints.NotBlank;

public class BookMemberRequest {
    @NotBlank
    private String openid;
    private String role;

    public String getOpenid() { return openid; }
    public void setOpenid(String openid) { this.openid = openid; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
}
