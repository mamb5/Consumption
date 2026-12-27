package com.duoshou.diary.ledger.service;

import com.duoshou.diary.ledger.dto.BudgetRequest;
import com.duoshou.diary.ledger.dto.BudgetResponse;

import java.util.List;

public interface BudgetService {
    /**
     * 查询预算列表（按日期落在周期内）。
     */
    List<BudgetResponse> listBudgets(String openid, String date);

    /**
     * 新建预算（支持周/月/自定义）。
     */
    BudgetResponse createBudget(String openid, BudgetRequest request);

    /**
     * 更新预算。
     */
    BudgetResponse updateBudget(String openid, Long id, BudgetRequest request);

    /**
     * 删除预算。
     */
    void deleteBudget(String openid, Long id);
}
