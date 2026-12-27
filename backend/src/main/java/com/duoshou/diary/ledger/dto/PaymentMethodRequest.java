package com.duoshou.diary.ledger.dto;

import jakarta.validation.constraints.NotBlank;

public class PaymentMethodRequest {
    @NotBlank
    private String name;
    private String icon;
    private Integer sortOrder;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getIcon() { return icon; }
    public void setIcon(String icon) { this.icon = icon; }
    public Integer getSortOrder() { return sortOrder; }
    public void setSortOrder(Integer sortOrder) { this.sortOrder = sortOrder; }
}
