package com.duoshou.diary.ledger.dto;

public class BookResponse {
    private Long id;
    private String name;
    private String type;
    private String role;

    public BookResponse(Long id, String name, String type, String role) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.role = role;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getType() { return type; }
    public String getRole() { return role; }
}
