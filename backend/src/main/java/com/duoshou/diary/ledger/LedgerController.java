package com.duoshou.diary.ledger;

import com.duoshou.diary.common.ApiResponse;
import com.duoshou.diary.exception.ApiException;
import com.duoshou.diary.ledger.dto.*;
import com.duoshou.diary.ledger.service.LedgerService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping("/ledger")
public class LedgerController {
    @Autowired
    private LedgerService ledgerService;

    /**
     * 新增记账。
     */
    @PostMapping("/entries")
    public ApiResponse<LedgerEntryResponse> createEntry(@Valid @RequestBody LedgerEntryRequest request,
                                                        Authentication authentication) {
        String openid = getOpenid(authentication);
        return ApiResponse.ok(ledgerService.createEntry(openid, request));
    }

    /**
     * 更新记账。
     */
    @PutMapping("/entries/{id}")
    public ApiResponse<LedgerEntryResponse> updateEntry(@PathVariable Long id,
                                                        @Valid @RequestBody LedgerEntryRequest request,
                                                        Authentication authentication) {
        String openid = getOpenid(authentication);
        return ApiResponse.ok(ledgerService.updateEntry(openid, id, request));
    }

    /**
     * 删除记账（软删除）。 
     */
    @DeleteMapping("/entries/{id}")
    public ApiResponse<Void> deleteEntry(@PathVariable Long id, Authentication authentication) {
        String openid = getOpenid(authentication);
        ledgerService.deleteEntry(openid, id);
        return ApiResponse.ok(null);
    }

    /**
     * 获取记账详情。
     */
    @GetMapping("/entries/{id}")
    public ApiResponse<LedgerEntryResponse> getEntry(@PathVariable Long id, Authentication authentication) {
        String openid = getOpenid(authentication);
        return ApiResponse.ok(ledgerService.getEntry(openid, id));
    }

    /**
     * 分页查询记账列表。
     */
    @GetMapping("/entries")
    public ApiResponse<PageResponse<LedgerEntryResponse>> listEntries(
            @RequestParam(required = false) String type,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime,
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "20") long size,
            Authentication authentication) {
        String openid = getOpenid(authentication);
        return ApiResponse.ok(ledgerService.listEntries(openid, type, categoryId, startTime, endTime, page, size));
    }

    /**
     * 获取统计汇总（首页/统计页）。
     */
    @GetMapping("/summary")
    public ApiResponse<LedgerSummaryResponse> getSummary(
            @RequestParam(required = false) String month,
            @RequestParam(required = false) String period,
            Authentication authentication) {
        String openid = getOpenid(authentication);
        return ApiResponse.ok(ledgerService.getSummary(openid, month, period));
    }

    /**
     * 导出记账（CSV）。
     */
    @GetMapping("/export")
    public ResponseEntity<byte[]> exportEntries(
            @RequestParam(required = false) String type,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime,
            Authentication authentication) {
        String openid = getOpenid(authentication);
        List<LedgerEntryResponse> entries = ledgerService.exportEntries(openid, type, categoryId, startTime, endTime);
        StringBuilder sb = new StringBuilder();
        sb.append("id,type,amount,currency,category,payment,occurredAt,note,merchant,location\n");
        for (LedgerEntryResponse entry : entries) {
            String category = entry.getCategory() == null ? "" : entry.getCategory().getName();
            String payment = entry.getPaymentMethod() == null ? "" : entry.getPaymentMethod().getName();
            sb.append(entry.getId()).append(',')
              .append(csv(entry.getType())).append(',')
              .append(entry.getAmount() == null ? "" : entry.getAmount()).append(',')
              .append("CNY").append(',')
              .append(csv(category)).append(',')
              .append(csv(payment)).append(',')
              .append(csv(entry.getOccurredAt())).append(',')
              .append(csv(entry.getNote())).append(',')
              .append(csv(entry.getMerchant())).append(',')
              .append(csv(entry.getLocation())).append('\n');
        }
        byte[] bytes = sb.toString().getBytes(StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=ledger-export.csv")
                .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                .body(bytes);
    }

    private String csv(String value) {
        if (value == null) return "";
        String v = value.replace("\"", "\"\"");
        if (v.contains(",") || v.contains("\n") || v.contains("\"")) {
            return "\"" + v + "\"";
        }
        return v;
    }

    /**
     * 查询分类（系统 + 用户）。
     */
    @GetMapping("/categories")
    public ApiResponse<List<CategoryResponse>> listCategories(@RequestParam(required = false) String type,
                                                              Authentication authentication) {
        String openid = getOpenid(authentication);
        return ApiResponse.ok(ledgerService.listCategories(openid, type));
    }

    /**
     * 新增分类。
     */
    @PostMapping("/categories")
    public ApiResponse<CategoryResponse> createCategory(@Valid @RequestBody CategoryRequest request,
                                                        Authentication authentication) {
        String openid = getOpenid(authentication);
        return ApiResponse.ok(ledgerService.createCategory(openid, request));
    }

    /**
     * 更新分类。
     */
    @PutMapping("/categories/{id}")
    public ApiResponse<CategoryResponse> updateCategory(@PathVariable Long id,
                                                        @Valid @RequestBody CategoryRequest request,
                                                        Authentication authentication) {
        String openid = getOpenid(authentication);
        return ApiResponse.ok(ledgerService.updateCategory(openid, id, request));
    }

    /**
     * 删除分类。
     */
    @DeleteMapping("/categories/{id}")
    public ApiResponse<Void> deleteCategory(@PathVariable Long id, Authentication authentication) {
        String openid = getOpenid(authentication);
        ledgerService.deleteCategory(openid, id);
        return ApiResponse.ok(null);
    }

    /**
     * 查询支付方式。
     */
    @GetMapping("/payment-methods")
    public ApiResponse<List<PaymentMethodResponse>> listPaymentMethods(Authentication authentication) {
        String openid = getOpenid(authentication);
        return ApiResponse.ok(ledgerService.listPaymentMethods(openid));
    }

    /**
     * 新增支付方式。
     */
    @PostMapping("/payment-methods")
    public ApiResponse<PaymentMethodResponse> createPaymentMethod(@Valid @RequestBody PaymentMethodRequest request,
                                                                  Authentication authentication) {
        String openid = getOpenid(authentication);
        return ApiResponse.ok(ledgerService.createPaymentMethod(openid, request));
    }

    /**
     * 更新支付方式。
     */
    @PutMapping("/payment-methods/{id}")
    public ApiResponse<PaymentMethodResponse> updatePaymentMethod(@PathVariable Long id,
                                                                  @Valid @RequestBody PaymentMethodRequest request,
                                                                  Authentication authentication) {
        String openid = getOpenid(authentication);
        return ApiResponse.ok(ledgerService.updatePaymentMethod(openid, id, request));
    }

    /**
     * 删除支付方式。
     */
    @DeleteMapping("/payment-methods/{id}")
    public ApiResponse<Void> deletePaymentMethod(@PathVariable Long id, Authentication authentication) {
        String openid = getOpenid(authentication);
        ledgerService.deletePaymentMethod(openid, id);
        return ApiResponse.ok(null);
    }

    /**
     * 查询标签。
     */
    @GetMapping("/tags")
    public ApiResponse<List<TagResponse>> listTags(Authentication authentication) {
        String openid = getOpenid(authentication);
        return ApiResponse.ok(ledgerService.listTags(openid));
    }

    /**
     * 新增标签。
     */
    @PostMapping("/tags")
    public ApiResponse<TagResponse> createTag(@Valid @RequestBody TagRequest request,
                                              Authentication authentication) {
        String openid = getOpenid(authentication);
        return ApiResponse.ok(ledgerService.createTag(openid, request));
    }

    private String getOpenid(Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            throw new ApiException(401, "未登录");
        }
        return authentication.getName();
    }
}
