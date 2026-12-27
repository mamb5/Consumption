package com.duoshou.diary.ledger.dto;

public class CategoryResponse {
    private Long id;
    private String type;
    private String name;
    private String icon;
    private String color;
    private Integer sortOrder;
    private Integer isSystem;

    public CategoryResponse(Long id, String type, String name, String icon, String color, Integer sortOrder, Integer isSystem) {
        this.id = id;
        this.type = type;
        this.name = name;
        this.icon = icon;
        this.color = color;
        this.sortOrder = sortOrder;
        this.isSystem = isSystem;
    }

    public Long getId() { return id; }
    public String getType() { return type; }
    public String getName() { return name; }
    public String getIcon() { return icon; }
    public String getColor() { return color; }
    public Integer getSortOrder() { return sortOrder; }
    public Integer getIsSystem() { return isSystem; }
}
