package com.duoshou.diary.ledger;

import com.duoshou.diary.common.ApiResponse;
import com.duoshou.diary.exception.ApiException;
import com.duoshou.diary.ledger.dto.BudgetRequest;
import com.duoshou.diary.ledger.dto.BudgetResponse;
import com.duoshou.diary.ledger.service.BudgetService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/budgets")
public class BudgetController {
    @Autowired
    private BudgetService budgetService;

    /**
     * 查询预算列表（按日期落在预算周期内）。
     */
    @GetMapping
    public ApiResponse<List<BudgetResponse>> listBudgets(@RequestParam(required = false) String date,
                                                         Authentication authentication) {
        String openid = getOpenid(authentication);
        return ApiResponse.ok(budgetService.listBudgets(openid, date));
    }

    /**
     * 创建预算（支持周/月/自定义周期）。
     */
    @PostMapping
    public ApiResponse<BudgetResponse> createBudget(@Valid @RequestBody BudgetRequest request,
                                                    Authentication authentication) {
        String openid = getOpenid(authentication);
        return ApiResponse.ok(budgetService.createBudget(openid, request));
    }

    /**
     * 更新预算。
     */
    @PutMapping("/{id}")
    public ApiResponse<BudgetResponse> updateBudget(@PathVariable Long id,
                                                    @Valid @RequestBody BudgetRequest request,
                                                    Authentication authentication) {
        String openid = getOpenid(authentication);
        return ApiResponse.ok(budgetService.updateBudget(openid, id, request));
    }

    /**
     * 删除预算。
     */
    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteBudget(@PathVariable Long id,
                                          Authentication authentication) {
        String openid = getOpenid(authentication);
        budgetService.deleteBudget(openid, id);
        return ApiResponse.ok(null);
    }

    private String getOpenid(Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            throw new ApiException(401, "未登录");
        }
        return authentication.getName();
    }
}
