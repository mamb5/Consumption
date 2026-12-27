package com.duoshou.diary.ledger.dto;

import java.math.BigDecimal;
import java.util.List;

public class LedgerSummaryResponse {
    private BigDecimal incomeTotal;
    private BigDecimal expenseTotal;
    private BigDecimal budget;
    private String saveTrend;
    private String topCategory;
    private String topCategoryRate;
    private BigDecimal maxExpense;
    private String maxExpenseLabel;
    private List<Integer> weeklyTrend;
    private String tip;
    private String mood;

    public LedgerSummaryResponse(BigDecimal incomeTotal, BigDecimal expenseTotal, BigDecimal budget, String saveTrend,
                                 String topCategory, String topCategoryRate, BigDecimal maxExpense,
                                 String maxExpenseLabel, List<Integer> weeklyTrend, String tip, String mood) {
        this.incomeTotal = incomeTotal;
        this.expenseTotal = expenseTotal;
        this.budget = budget;
        this.saveTrend = saveTrend;
        this.topCategory = topCategory;
        this.topCategoryRate = topCategoryRate;
        this.maxExpense = maxExpense;
        this.maxExpenseLabel = maxExpenseLabel;
        this.weeklyTrend = weeklyTrend;
        this.tip = tip;
        this.mood = mood;
    }

    public BigDecimal getIncomeTotal() { return incomeTotal; }
    public BigDecimal getExpenseTotal() { return expenseTotal; }
    public BigDecimal getBudget() { return budget; }
    public String getSaveTrend() { return saveTrend; }
    public String getTopCategory() { return topCategory; }
    public String getTopCategoryRate() { return topCategoryRate; }
    public BigDecimal getMaxExpense() { return maxExpense; }
    public String getMaxExpenseLabel() { return maxExpenseLabel; }
    public List<Integer> getWeeklyTrend() { return weeklyTrend; }
    public String getTip() { return tip; }
    public String getMood() { return mood; }
}
