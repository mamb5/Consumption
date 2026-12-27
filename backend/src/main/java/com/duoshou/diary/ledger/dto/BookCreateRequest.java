package com.duoshou.diary.ledger.dto;

import jakarta.validation.constraints.NotBlank;

public class BookCreateRequest {
    @NotBlank
    private String name;
    private String type;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
}
