package com.duoshou.diary.ledger.dto;

import java.math.BigDecimal;

public class LedgerEntryResponse {
    private Long id;
    private String type;
    private BigDecimal amount;
    private Long categoryId;
    private Long paymentMethodId;
    private String occurredAt;
    private String note;
    private String merchant;
    private String location;
    private CategorySummary category;
    private PaymentMethodSummary paymentMethod;
    private TagSummary[] tags;

    public static class CategorySummary {
        private Long id;
        private String name;
        private String icon;

        public CategorySummary(Long id, String name, String icon) {
            this.id = id;
            this.name = name;
            this.icon = icon;
        }

        public Long getId() { return id; }
        public String getName() { return name; }
        public String getIcon() { return icon; }
    }

    public static class PaymentMethodSummary {
        private Long id;
        private String name;

        public PaymentMethodSummary(Long id, String name) {
            this.id = id;
            this.name = name;
        }

        public Long getId() { return id; }
        public String getName() { return name; }
    }

    public static class TagSummary {
        private Long id;
        private String name;

        public TagSummary(Long id, String name) {
            this.id = id;
            this.name = name;
        }

        public Long getId() { return id; }
        public String getName() { return name; }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public Long getCategoryId() { return categoryId; }
    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }
    public Long getPaymentMethodId() { return paymentMethodId; }
    public void setPaymentMethodId(Long paymentMethodId) { this.paymentMethodId = paymentMethodId; }
    public String getOccurredAt() { return occurredAt; }
    public void setOccurredAt(String occurredAt) { this.occurredAt = occurredAt; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
    public String getMerchant() { return merchant; }
    public void setMerchant(String merchant) { this.merchant = merchant; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public CategorySummary getCategory() { return category; }
    public void setCategory(CategorySummary category) { this.category = category; }
    public PaymentMethodSummary getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(PaymentMethodSummary paymentMethod) { this.paymentMethod = paymentMethod; }
    public TagSummary[] getTags() { return tags; }
    public void setTags(TagSummary[] tags) { this.tags = tags; }
}
