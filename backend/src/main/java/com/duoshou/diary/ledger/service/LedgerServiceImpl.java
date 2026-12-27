package com.duoshou.diary.ledger.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.duoshou.diary.exception.ApiException;
import com.duoshou.diary.ledger.dto.*;
import com.duoshou.diary.ledger.entity.*;
import com.duoshou.diary.ledger.mapper.*;
import com.duoshou.diary.user.entity.User;
import com.duoshou.diary.user.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class LedgerServiceImpl implements LedgerService {
    private static final String DEFAULT_CURRENCY = "CNY";
    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final DateTimeFormatter DATE_ONLY = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    
    @Autowired
    private LedgerEntryMapper entryMapper;
    @Autowired
    private CategoryMapper categoryMapper;
    @Autowired
    private PaymentMethodMapper paymentMethodMapper;
    @Autowired
    private TagMapper tagMapper;
    @Autowired
    private LedgerEntryTagMapper entryTagMapper;
    @Autowired
    private BudgetMapper budgetMapper;
    @Autowired
    private UserService userService;
    @Autowired
    private BookService bookService;

    @Override
    public LedgerEntryResponse createEntry(String openid, LedgerEntryRequest request) {
        Long userId = getUserId(openid);
        Long bookId = getCurrentBookId(openid);
        LedgerEntry entry = new LedgerEntry();
        entry.setBookId(bookId);
        entry.setUserId(userId);
        entry.setType(request.getType());
        entry.setAmount(request.getAmount());
        entry.setCategoryId(request.getCategoryId());
        entry.setPaymentMethodId(request.getPaymentMethodId());
        entry.setCurrency(DEFAULT_CURRENCY);
        entry.setOccurredAt(parseDateTime(request.getOccurredAt()));
        entry.setNote(request.getNote());
        entry.setMerchant(request.getMerchant());
        entry.setLocation(request.getLocation());
        LocalDateTime now = LocalDateTime.now();
        entry.setCreatedAt(now);
        entry.setUpdatedAt(now);
        entryMapper.insert(entry);
        syncTags(userId, entry.getId(), request.getTagNames());
        return toResponse(entry);
    }

    @Override
    public LedgerEntryResponse updateEntry(String openid, Long id, LedgerEntryRequest request) {
        LedgerEntry entry = getEditableEntry(openid, id);
        entry.setType(request.getType());
        entry.setAmount(request.getAmount());
        entry.setCategoryId(request.getCategoryId());
        entry.setPaymentMethodId(request.getPaymentMethodId());
        entry.setOccurredAt(parseDateTime(request.getOccurredAt()));
        entry.setNote(request.getNote());
        entry.setMerchant(request.getMerchant());
        entry.setLocation(request.getLocation());
        entry.setUpdatedAt(LocalDateTime.now());
        entryMapper.updateById(entry);
        syncTags(entry.getUserId(), entry.getId(), request.getTagNames());
        return toResponse(entry);
    }

    @Override
    public void deleteEntry(String openid, Long id) {
        LedgerEntry entry = getEditableEntry(openid, id);
        entry.setDeletedAt(LocalDateTime.now());
        entryMapper.updateById(entry);
    }

    @Override
    public LedgerEntryResponse getEntry(String openid, Long id) {
        LedgerEntry entry = getEntryInCurrentBook(openid, id);
        return toResponse(entry);
    }

    @Override
    public PageResponse<LedgerEntryResponse> listEntries(String openid, String type, Long categoryId,
                                                         String startTime, String endTime,
                                                         long page, long size) {
        Long bookId = getCurrentBookId(openid);
        QueryWrapper<LedgerEntry> wrapper = new QueryWrapper<>();
        wrapper.eq("book_id", bookId)
                .isNull("deleted_at")
                .orderByDesc("occurred_at");
        if (type != null && !type.isBlank()) {
            wrapper.eq("type", type);
        }
        if (categoryId != null) {
            wrapper.eq("category_id", categoryId);
        }
        LocalDateTime start = parseDateTimeNullable(startTime);
        LocalDateTime end = parseDateTimeNullable(endTime);
        if (start != null && end != null) {
            wrapper.between("occurred_at", start, end);
        }
        Page<LedgerEntry> pageObj = new Page<>(page, size);
        Page<LedgerEntry> result = entryMapper.selectPage(pageObj, wrapper);
        List<LedgerEntryResponse> records = result.getRecords().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
        return new PageResponse<>(records, result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Override
    public List<LedgerEntryResponse> exportEntries(String openid, String type, Long categoryId, String startTime, String endTime) {
        Long bookId = getCurrentBookId(openid);
        QueryWrapper<LedgerEntry> wrapper = new QueryWrapper<>();
        wrapper.eq("book_id", bookId)
                .isNull("deleted_at")
                .orderByDesc("occurred_at");
        if (type != null && !type.isBlank()) {
            wrapper.eq("type", type);
        }
        if (categoryId != null) {
            wrapper.eq("category_id", categoryId);
        }
        LocalDateTime start = parseDateTimeNullable(startTime);
        LocalDateTime end = parseDateTimeNullable(endTime);
        if (start != null && end != null) {
            wrapper.between("occurred_at", start, end);
        }
        List<LedgerEntry> entries = entryMapper.selectList(wrapper);
        return entries.stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Override
    public LedgerSummaryResponse getSummary(String openid, String month, String period) {
        Long bookId = getCurrentBookId(openid);
        DateRange range = resolveRange(month, period);
        QueryWrapper<LedgerEntry> wrapper = new QueryWrapper<>();
        wrapper.eq("book_id", bookId)
                .isNull("deleted_at")
                .between("occurred_at", range.start, range.end)
                .orderByDesc("occurred_at");
        List<LedgerEntry> entries = entryMapper.selectList(wrapper);

        BigDecimal incomeTotal = BigDecimal.ZERO;
        BigDecimal expenseTotal = BigDecimal.ZERO;
        Map<Long, BigDecimal> categorySums = new HashMap<>();
        LedgerEntry maxExpenseEntry = null;

        for (LedgerEntry entry : entries) {
            BigDecimal amount = entry.getAmount() == null ? BigDecimal.ZERO : entry.getAmount();
            if ("INCOME".equalsIgnoreCase(entry.getType())) {
                incomeTotal = incomeTotal.add(amount);
            } else {
                expenseTotal = expenseTotal.add(amount);
                if (entry.getCategoryId() != null) {
                    categorySums.merge(entry.getCategoryId(), amount, BigDecimal::add);
                }
                if (maxExpenseEntry == null || amount.compareTo(maxExpenseEntry.getAmount()) > 0) {
                    maxExpenseEntry = entry;
                }
            }
        }

        String topCategory = "";
        String topCategoryRate = "";
        if (!categorySums.isEmpty() && expenseTotal.compareTo(BigDecimal.ZERO) > 0) {
            Long topCategoryId = categorySums.entrySet().stream()
                    .max(Map.Entry.comparingByValue())
                    .map(Map.Entry::getKey)
                    .orElse(null);
            if (topCategoryId != null) {
                Category category = categoryMapper.selectById(topCategoryId);
                topCategory = category != null ? category.getName() : "";
                BigDecimal topAmount = categorySums.getOrDefault(topCategoryId, BigDecimal.ZERO);
                BigDecimal rate = topAmount.multiply(BigDecimal.valueOf(100))
                        .divide(expenseTotal, 1, RoundingMode.HALF_UP);
                topCategoryRate = rate + "%";
            }
        }

        BigDecimal maxExpense = maxExpenseEntry == null ? BigDecimal.ZERO : maxExpenseEntry.getAmount();
        String maxExpenseLabel = "";
        if (maxExpenseEntry != null) {
            String merchant = maxExpenseEntry.getMerchant();
            Category category = maxExpenseEntry.getCategoryId() == null ? null : categoryMapper.selectById(maxExpenseEntry.getCategoryId());
            String categoryName = category == null ? "" : category.getName();
            String label = merchant != null && !merchant.isBlank() ? merchant : categoryName;
            String date = formatDate(maxExpenseEntry.getOccurredAt());
            maxExpenseLabel = label.isBlank() ? date : label + " · " + date;
        }

        List<Integer> weeklyTrend = buildWeeklyTrend(entries, range);
        BigDecimal budgetTotal = resolveBudgetTotal(bookId, range);

        return new LedgerSummaryResponse(
                incomeTotal,
                expenseTotal,
                budgetTotal,
                budgetTotal.compareTo(BigDecimal.ZERO) > 0
                        ? expenseTotal.multiply(BigDecimal.valueOf(100))
                            .divide(budgetTotal, 1, RoundingMode.HALF_UP) + "%"
                        : "0%",
                topCategory,
                topCategoryRate,
                maxExpense,
                maxExpenseLabel,
                weeklyTrend,
                "保持稳定的记录节奏，会更容易控制花销。",
                "稳定"
        );
    }

    @Override
    public List<CategoryResponse> listCategories(String openid, String type) {
        Long userId = getUserId(openid);
        QueryWrapper<Category> wrapper = new QueryWrapper<>();
        if (type != null && !type.isBlank()) {
            wrapper.eq("type", type);
        }
        wrapper.and(w -> w.isNull("user_id").or().eq("user_id", userId))
                .orderByAsc("sort_order")
                .orderByAsc("id");
        return categoryMapper.selectList(wrapper).stream()
                .map(category -> new CategoryResponse(
                        category.getId(),
                        category.getType(),
                        category.getName(),
                        category.getIcon(),
                        category.getColor(),
                        category.getSortOrder(),
                        category.getIsSystem()
                ))
                .collect(Collectors.toList());
    }

    @Override
    public CategoryResponse createCategory(String openid, CategoryRequest request) {
        Long userId = getUserId(openid);
        Category category = new Category();
        category.setUserId(userId);
        category.setType(request.getType());
        category.setName(request.getName());
        category.setIcon(request.getIcon());
        category.setColor(request.getColor());
        category.setSortOrder(request.getSortOrder() == null ? 0 : request.getSortOrder());
        category.setIsSystem(0);
        LocalDateTime now = LocalDateTime.now();
        category.setCreatedAt(now);
        category.setUpdatedAt(now);
        categoryMapper.insert(category);
        return new CategoryResponse(category.getId(), category.getType(), category.getName(), category.getIcon(), category.getColor(), category.getSortOrder(), category.getIsSystem());
    }

    @Override
    public CategoryResponse updateCategory(String openid, Long id, CategoryRequest request) {
        Long userId = getUserId(openid);
        Category category = categoryMapper.selectById(id);
        if (category == null) {
            throw new ApiException(404, "分类不存在");
        }
        if (category.getUserId() == null || !category.getUserId().equals(userId)) {
            throw new ApiException(403, "无权限修改该分类");
        }
        category.setType(request.getType());
        category.setName(request.getName());
        category.setIcon(request.getIcon());
        category.setColor(request.getColor());
        category.setSortOrder(request.getSortOrder() == null ? 0 : request.getSortOrder());
        category.setUpdatedAt(LocalDateTime.now());
        categoryMapper.updateById(category);
        return new CategoryResponse(category.getId(), category.getType(), category.getName(), category.getIcon(), category.getColor(), category.getSortOrder(), category.getIsSystem());
    }

    @Override
    public void deleteCategory(String openid, Long id) {
        Long userId = getUserId(openid);
        Category category = categoryMapper.selectById(id);
        if (category == null) {
            return;
        }
        if (category.getUserId() == null || !category.getUserId().equals(userId)) {
            throw new ApiException(403, "无权限删除该分类");
        }
        categoryMapper.deleteById(id);
    }

    @Override
    public List<PaymentMethodResponse> listPaymentMethods(String openid) {
        Long userId = getUserId(openid);
        QueryWrapper<PaymentMethod> wrapper = new QueryWrapper<>();
        wrapper.and(w -> w.isNull("user_id").or().eq("user_id", userId))
                .orderByAsc("sort_order")
                .orderByAsc("id");
        return paymentMethodMapper.selectList(wrapper).stream()
                .map(method -> new PaymentMethodResponse(
                        method.getId(),
                        method.getName(),
                        method.getIcon(),
                        method.getSortOrder(),
                        method.getIsSystem()
                ))
                .collect(Collectors.toList());
    }

    @Override
    public PaymentMethodResponse createPaymentMethod(String openid, PaymentMethodRequest request) {
        Long userId = getUserId(openid);
        PaymentMethod method = new PaymentMethod();
        method.setUserId(userId);
        method.setName(request.getName());
        method.setIcon(request.getIcon());
        method.setSortOrder(request.getSortOrder() == null ? 0 : request.getSortOrder());
        method.setIsSystem(0);
        LocalDateTime now = LocalDateTime.now();
        method.setCreatedAt(now);
        method.setUpdatedAt(now);
        paymentMethodMapper.insert(method);
        return new PaymentMethodResponse(method.getId(), method.getName(), method.getIcon(), method.getSortOrder(), method.getIsSystem());
    }

    @Override
    public PaymentMethodResponse updatePaymentMethod(String openid, Long id, PaymentMethodRequest request) {
        Long userId = getUserId(openid);
        PaymentMethod method = paymentMethodMapper.selectById(id);
        if (method == null) {
            throw new ApiException(404, "支付方式不存在");
        }
        if (method.getUserId() == null || !method.getUserId().equals(userId)) {
            throw new ApiException(403, "无权限修改该支付方式");
        }
        method.setName(request.getName());
        method.setIcon(request.getIcon());
        method.setSortOrder(request.getSortOrder() == null ? 0 : request.getSortOrder());
        method.setUpdatedAt(LocalDateTime.now());
        paymentMethodMapper.updateById(method);
        return new PaymentMethodResponse(method.getId(), method.getName(), method.getIcon(), method.getSortOrder(), method.getIsSystem());
    }

    @Override
    public void deletePaymentMethod(String openid, Long id) {
        Long userId = getUserId(openid);
        PaymentMethod method = paymentMethodMapper.selectById(id);
        if (method == null) {
            return;
        }
        if (method.getUserId() == null || !method.getUserId().equals(userId)) {
            throw new ApiException(403, "无权限删除该支付方式");
        }
        paymentMethodMapper.deleteById(id);
    }

    @Override
    public List<TagResponse> listTags(String openid) {
        Long userId = getUserId(openid);
        QueryWrapper<Tag> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId).orderByAsc("id");
        return tagMapper.selectList(wrapper).stream()
                .map(tag -> new TagResponse(tag.getId(), tag.getName()))
                .collect(Collectors.toList());
    }

    @Override
    public TagResponse createTag(String openid, TagRequest request) {
        Long userId = getUserId(openid);
        Tag existing = tagMapper.selectOne(new QueryWrapper<Tag>()
                .eq("user_id", userId)
                .eq("name", request.getName()));
        if (existing != null) {
            return new TagResponse(existing.getId(), existing.getName());
        }
        Tag tag = new Tag();
        tag.setUserId(userId);
        tag.setName(request.getName());
        tag.setCreatedAt(LocalDateTime.now());
        tagMapper.insert(tag);
        return new TagResponse(tag.getId(), tag.getName());
    }

    private LedgerEntry getEntryInCurrentBook(String openid, Long id) {
        Long bookId = getCurrentBookId(openid);
        LedgerEntry entry = entryMapper.selectById(id);
        if (entry == null || entry.getDeletedAt() != null) {
            throw new ApiException(404, "记账不存在");
        }
        if (entry.getBookId() == null || !entry.getBookId().equals(bookId)) {
            throw new ApiException(404, "记账不存在");
        }
        return entry;
    }

    private LedgerEntry getEditableEntry(String openid, Long id) {
        LedgerEntry entry = getEntryInCurrentBook(openid, id);
        Long userId = getUserId(openid);
        if (!entry.getUserId().equals(userId)) {
            throw new ApiException(403, "无权限修改该记账");
        }
        return entry;
    }

    private void syncTags(Long userId, Long entryId, String[] tagNames) {
        entryTagMapper.deleteByEntryId(entryId);
        if (tagNames == null || tagNames.length == 0) {
            return;
        }
        Set<String> normalized = new LinkedHashSet<>();
        for (String name : tagNames) {
            if (name == null) continue;
            String trimmed = name.trim();
            if (!trimmed.isBlank()) {
                normalized.add(trimmed);
            }
        }
        for (String name : normalized) {
            Tag tag = tagMapper.selectOne(new QueryWrapper<Tag>()
                    .eq("user_id", userId)
                    .eq("name", name));
            if (tag == null) {
                tag = new Tag();
                tag.setUserId(userId);
                tag.setName(name);
                tag.setCreatedAt(LocalDateTime.now());
                tagMapper.insert(tag);
            }
            entryTagMapper.insert(entryId, tag.getId());
        }
    }

    private LedgerEntryResponse toResponse(LedgerEntry entry) {
        LedgerEntryResponse response = new LedgerEntryResponse();
        response.setId(entry.getId());
        response.setType(entry.getType());
        response.setAmount(entry.getAmount());
        response.setCategoryId(entry.getCategoryId());
        response.setPaymentMethodId(entry.getPaymentMethodId());
        response.setOccurredAt(formatDateTime(entry.getOccurredAt()));
        response.setNote(entry.getNote());
        response.setMerchant(entry.getMerchant());
        response.setLocation(entry.getLocation());

        if (entry.getCategoryId() != null) {
            Category category = categoryMapper.selectById(entry.getCategoryId());
            if (category != null) {
                response.setCategory(new LedgerEntryResponse.CategorySummary(
                        category.getId(), category.getName(), category.getIcon()
                ));
            }
        }
        if (entry.getPaymentMethodId() != null) {
            PaymentMethod method = paymentMethodMapper.selectById(entry.getPaymentMethodId());
            if (method != null) {
                response.setPaymentMethod(new LedgerEntryResponse.PaymentMethodSummary(
                        method.getId(), method.getName()
                ));
            }
        }
        List<Tag> tags = entryTagMapper.selectTagsByEntryId(entry.getId());
        if (tags != null && !tags.isEmpty()) {
            LedgerEntryResponse.TagSummary[] tagSummaries = tags.stream()
                    .map(tag -> new LedgerEntryResponse.TagSummary(tag.getId(), tag.getName()))
                    .toArray(LedgerEntryResponse.TagSummary[]::new);
            response.setTags(tagSummaries);
        }
        return response;
    }

    private Long getUserId(String openid) {
        User user = userService.findOrCreateByOpenid(openid);
        return user.getId();
    }

    private Long getCurrentBookId(String openid) {
        return bookService.getCurrentBook(openid).getId();
    }

    private LocalDateTime parseDateTime(String value) {
        if (value == null) {
            return LocalDateTime.now();
        }
        try {
            return LocalDateTime.parse(value, DATE_TIME);
        } catch (DateTimeParseException ex) {
            try {
                return LocalDateTime.parse(value.replace("T", " "), DATE_TIME);
            } catch (DateTimeParseException ex2) {
                return LocalDateTime.parse(value);
            }
        }
    }

    private LocalDateTime parseDateTimeNullable(String value) {
        if (value == null || value.isBlank()) return null;
        try {
            return LocalDateTime.parse(value, DATE_TIME);
        } catch (DateTimeParseException ex) {
            try {
                return LocalDate.parse(value, DATE_ONLY).atStartOfDay();
            } catch (DateTimeParseException ex2) {
                return null;
            }
        }
    }

    private String formatDateTime(LocalDateTime time) {
        if (time == null) return null;
        return time.format(DATE_TIME);
    }

    private String formatDate(LocalDateTime time) {
        if (time == null) return "";
        return time.toLocalDate().format(DATE_ONLY);
    }

    private static class DateRange {
        private final LocalDateTime start;
        private final LocalDateTime end;

        private DateRange(LocalDateTime start, LocalDateTime end) {
            this.start = start;
            this.end = end;
        }
    }

    private DateRange resolveRange(String month, String period) {
        LocalDate today = LocalDate.now();
        if ("week".equalsIgnoreCase(period)) {
            LocalDate start = today.minusDays(6);
            return new DateRange(start.atStartOfDay(), today.atTime(LocalTime.MAX));
        }
        if ("current".equalsIgnoreCase(month)) {
            LocalDate start = today.withDayOfMonth(1);
            LocalDate end = today.withDayOfMonth(today.lengthOfMonth());
            return new DateRange(start.atStartOfDay(), end.atTime(LocalTime.MAX));
        }
        LocalDate start = today.withDayOfMonth(1);
        LocalDate end = today.withDayOfMonth(today.lengthOfMonth());
        return new DateRange(start.atStartOfDay(), end.atTime(LocalTime.MAX));
    }

    private BigDecimal resolveBudgetTotal(Long bookId, DateRange range) {
        LocalDate startDate = range.start.toLocalDate();
        LocalDate endDate = range.end.toLocalDate();
        QueryWrapper<Budget> wrapper = new QueryWrapper<>();
        wrapper.eq("book_id", bookId)
                .le("period_start", endDate)
                .ge("period_end", startDate);
        List<Budget> budgets = budgetMapper.selectList(wrapper);
        if (budgets == null || budgets.isEmpty()) {
            return BigDecimal.ZERO;
        }
        BigDecimal totalBudget = budgets.stream()
                .filter(b -> b.getCategoryId() == null)
                .map(b -> b.getAmount() == null ? BigDecimal.ZERO : b.getAmount())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        if (totalBudget.compareTo(BigDecimal.ZERO) > 0) {
            return totalBudget;
        }
        return budgets.stream()
                .map(b -> b.getAmount() == null ? BigDecimal.ZERO : b.getAmount())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private List<Integer> buildWeeklyTrend(List<LedgerEntry> entries, DateRange range) {
        LocalDate start = range.start.toLocalDate();
        LocalDate end = range.end.toLocalDate();
        long days = java.time.temporal.ChronoUnit.DAYS.between(start, end) + 1;

        // <= 7 days: return daily values
        if (days <= 7) {
            Map<LocalDate, BigDecimal> sums = new HashMap<>();
            for (LedgerEntry entry : entries) {
                if (!"EXPENSE".equalsIgnoreCase(entry.getType())) {
                    continue;
                }
                LocalDate day = entry.getOccurredAt().toLocalDate();
                if (day.isBefore(start) || day.isAfter(end)) {
                    continue;
                }
                sums.merge(day, entry.getAmount() == null ? BigDecimal.ZERO : entry.getAmount(), BigDecimal::add);
            }
            List<Integer> daily = new ArrayList<>();
            for (int i = 0; i < days; i++) {
                LocalDate day = start.plusDays(i);
                BigDecimal value = sums.getOrDefault(day, BigDecimal.ZERO);
                daily.add(value.setScale(0, RoundingMode.HALF_UP).intValue());
            }
            // Pad to 7 items for UI consistency
            while (daily.size() < 7) {
                daily.add(0);
            }
            return daily;
        }

        // > 7 days: bucket into 7 segments across the range
        BigDecimal[] buckets = new BigDecimal[7];
        for (int i = 0; i < 7; i++) {
            buckets[i] = BigDecimal.ZERO;
        }
        for (LedgerEntry entry : entries) {
            if (!"EXPENSE".equalsIgnoreCase(entry.getType())) {
                continue;
            }
            LocalDate day = entry.getOccurredAt().toLocalDate();
            if (day.isBefore(start) || day.isAfter(end)) {
                continue;
            }
            long offset = java.time.temporal.ChronoUnit.DAYS.between(start, day);
            int index = (int) Math.min(6, Math.floor((double) offset / (double) days * 7.0));
            BigDecimal amount = entry.getAmount() == null ? BigDecimal.ZERO : entry.getAmount();
            buckets[index] = buckets[index].add(amount);
        }
        List<Integer> result = new ArrayList<>();
        for (BigDecimal value : buckets) {
            result.add(value.setScale(0, RoundingMode.HALF_UP).intValue());
        }
        return result;
    }
}
