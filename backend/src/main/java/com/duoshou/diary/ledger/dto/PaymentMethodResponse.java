package com.duoshou.diary.ledger.dto;

public class PaymentMethodResponse {
    private Long id;
    private String name;
    private String icon;
    private Integer sortOrder;
    private Integer isSystem;

    public PaymentMethodResponse(Long id, String name, String icon, Integer sortOrder, Integer isSystem) {
        this.id = id;
        this.name = name;
        this.icon = icon;
        this.sortOrder = sortOrder;
        this.isSystem = isSystem;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getIcon() { return icon; }
    public Integer getSortOrder() { return sortOrder; }
    public Integer getIsSystem() { return isSystem; }
}
