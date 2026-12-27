package com.duoshou.diary.ledger.dto;

import java.math.BigDecimal;

public class BudgetResponse {
    private Long id;
    private Long categoryId;
    private String periodType;
    private String periodStart;
    private String periodEnd;
    private BigDecimal amount;
    private BigDecimal usedAmount;

    public BudgetResponse(Long id, Long categoryId, String periodType, String periodStart, String periodEnd,
                          BigDecimal amount, BigDecimal usedAmount) {
        this.id = id;
        this.categoryId = categoryId;
        this.periodType = periodType;
        this.periodStart = periodStart;
        this.periodEnd = periodEnd;
        this.amount = amount;
        this.usedAmount = usedAmount;
    }

    public Long getId() { return id; }
    public Long getCategoryId() { return categoryId; }
    public String getPeriodType() { return periodType; }
    public String getPeriodStart() { return periodStart; }
    public String getPeriodEnd() { return periodEnd; }
    public BigDecimal getAmount() { return amount; }
    public BigDecimal getUsedAmount() { return usedAmount; }
}
