package com.duoshou.diary.ledger.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.duoshou.diary.exception.ApiException;
import com.duoshou.diary.ledger.dto.BudgetRequest;
import com.duoshou.diary.ledger.dto.BudgetResponse;
import com.duoshou.diary.ledger.entity.Budget;
import com.duoshou.diary.ledger.entity.LedgerEntry;
import com.duoshou.diary.ledger.mapper.BudgetMapper;
import com.duoshou.diary.ledger.mapper.LedgerEntryMapper;
import com.duoshou.diary.user.entity.User;
import com.duoshou.diary.user.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
public class BudgetServiceImpl implements BudgetService {
    private static final DateTimeFormatter DATE_ONLY = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    @Autowired
    private BudgetMapper budgetMapper;
    @Autowired
    private LedgerEntryMapper ledgerEntryMapper;
    @Autowired
    private UserService userService;
    @Autowired
    private BookService bookService;

    @Override
    public List<BudgetResponse> listBudgets(String openid, String date) {
        User user = getUser(openid);
        Long bookId = bookService.getCurrentBook(openid).getId();
        LocalDate targetDate = date == null ? LocalDate.now() : LocalDate.parse(date, DATE_ONLY);
        QueryWrapper<Budget> wrapper = new QueryWrapper<>();
        wrapper.eq("book_id", bookId)
                .le("period_start", targetDate)
                .ge("period_end", targetDate)
                .orderByDesc("id");
        List<Budget> budgets = budgetMapper.selectList(wrapper);
        List<BudgetResponse> responses = new ArrayList<>();
        for (Budget budget : budgets) {
            BigDecimal used = calcUsedAmount(bookId, budget.getCategoryId(), budget.getPeriodStart(), budget.getPeriodEnd());
            responses.add(new BudgetResponse(
                    budget.getId(),
                    budget.getCategoryId(),
                    budget.getPeriodType(),
                    budget.getPeriodStart().format(DATE_ONLY),
                    budget.getPeriodEnd().format(DATE_ONLY),
                    budget.getAmount(),
                    used
            ));
        }
        return responses;
    }

    @Override
    public BudgetResponse createBudget(String openid, BudgetRequest request) {
        User user = getUser(openid);
        Long bookId = bookService.getCurrentBook(openid).getId();
        DateRange range = resolveRange(request.getPeriodType(), request.getPeriodStart(), request.getPeriodEnd());
        Budget budget = new Budget();
        budget.setBookId(bookId);
        budget.setUserId(user.getId());
        budget.setCategoryId(request.getCategoryId());
        budget.setPeriodType(request.getPeriodType());
        budget.setPeriodStart(range.start);
        budget.setPeriodEnd(range.end);
        budget.setAmount(request.getAmount());
        budget.setCreatedAt(LocalDateTime.now());
        budget.setUpdatedAt(LocalDateTime.now());
        budgetMapper.insert(budget);

        BigDecimal used = calcUsedAmount(bookId, budget.getCategoryId(), range.start, range.end);
        return new BudgetResponse(
                budget.getId(),
                budget.getCategoryId(),
                budget.getPeriodType(),
                budget.getPeriodStart().format(DATE_ONLY),
                budget.getPeriodEnd().format(DATE_ONLY),
                budget.getAmount(),
                used
        );
    }

    @Override
    public BudgetResponse updateBudget(String openid, Long id, BudgetRequest request) {
        Budget budget = budgetMapper.selectById(id);
        if (budget == null) {
            throw new ApiException(404, "预算不存在");
        }
        Long currentBookId = bookService.getCurrentBook(openid).getId();
        if (!budget.getBookId().equals(currentBookId)) {
            throw new ApiException(403, "无权限修改该预算");
        }
        DateRange range = resolveRange(request.getPeriodType(), request.getPeriodStart(), request.getPeriodEnd());
        budget.setCategoryId(request.getCategoryId());
        budget.setPeriodType(request.getPeriodType());
        budget.setPeriodStart(range.start);
        budget.setPeriodEnd(range.end);
        budget.setAmount(request.getAmount());
        budget.setUpdatedAt(LocalDateTime.now());
        budgetMapper.updateById(budget);

        BigDecimal used = calcUsedAmount(budget.getBookId(), budget.getCategoryId(), range.start, range.end);
        return new BudgetResponse(
                budget.getId(),
                budget.getCategoryId(),
                budget.getPeriodType(),
                budget.getPeriodStart().format(DATE_ONLY),
                budget.getPeriodEnd().format(DATE_ONLY),
                budget.getAmount(),
                used
        );
    }

    @Override
    public void deleteBudget(String openid, Long id) {
        Budget budget = budgetMapper.selectById(id);
        if (budget == null) {
            return;
        }
        Long currentBookId = bookService.getCurrentBook(openid).getId();
        if (!budget.getBookId().equals(currentBookId)) {
            throw new ApiException(403, "无权限删除该预算");
        }
        budgetMapper.deleteById(id);
    }

    private BigDecimal calcUsedAmount(Long bookId, Long categoryId, LocalDate start, LocalDate end) {
        QueryWrapper<LedgerEntry> wrapper = new QueryWrapper<>();
        wrapper.eq("book_id", bookId)
                .eq("type", "EXPENSE")
                .between("occurred_at", start.atStartOfDay(), end.atTime(23, 59, 59));
        if (categoryId != null) {
            wrapper.eq("category_id", categoryId);
        }
        List<LedgerEntry> entries = ledgerEntryMapper.selectList(wrapper);
        BigDecimal used = BigDecimal.ZERO;
        for (LedgerEntry entry : entries) {
            if (entry.getAmount() != null) {
                used = used.add(entry.getAmount());
            }
        }
        return used;
    }

    private DateRange resolveRange(String periodType, String start, String end) {
        LocalDate today = LocalDate.now();
        if ("WEEK".equalsIgnoreCase(periodType)) {
            LocalDate s = today.minusDays(today.getDayOfWeek().getValue() - 1L);
            LocalDate e = s.plusDays(6);
            return new DateRange(s, e);
        }
        if ("MONTH".equalsIgnoreCase(periodType)) {
            LocalDate s = today.withDayOfMonth(1);
            LocalDate e = today.withDayOfMonth(today.lengthOfMonth());
            return new DateRange(s, e);
        }
        if (start == null || end == null) {
            throw new ApiException(400, "自定义周期必须传入起止日期");
        }
        return new DateRange(LocalDate.parse(start, DATE_ONLY), LocalDate.parse(end, DATE_ONLY));
    }

    private User getUser(String openid) {
        User user = userService.findOrCreateByOpenid(openid);
        if (user == null) {
            throw new ApiException(404, "用户不存在");
        }
        return user;
    }

    private static class DateRange {
        private final LocalDate start;
        private final LocalDate end;

        private DateRange(LocalDate start, LocalDate end) {
            this.start = start;
            this.end = end;
        }
    }
}
