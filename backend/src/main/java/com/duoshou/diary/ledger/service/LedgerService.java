package com.duoshou.diary.ledger.service;

import com.duoshou.diary.ledger.dto.*;

import java.util.List;

/**
 * Ledger domain service interface.
 */
public interface LedgerService {
    /**
     * Create a ledger entry.
     */
    LedgerEntryResponse createEntry(String openid, LedgerEntryRequest request);

    /**
     * Update a ledger entry.
     */
    LedgerEntryResponse updateEntry(String openid, Long id, LedgerEntryRequest request);

    /**
     * Soft delete a ledger entry.
     */
    void deleteEntry(String openid, Long id);

    /**
     * Get a ledger entry detail.
     */
    LedgerEntryResponse getEntry(String openid, Long id);

    /**
     * List ledger entries with filters and pagination.
     */
    PageResponse<LedgerEntryResponse> listEntries(String openid, String type, Long categoryId,
                                                  String startTime, String endTime,
                                                  long page, long size);

    /**
     * Get summary for home/statistics.
     */
    LedgerSummaryResponse getSummary(String openid, String month, String period);

    /**
     * List categories (system + user).
     */
    List<CategoryResponse> listCategories(String openid, String type);

    /**
     * Create category.
     */
    CategoryResponse createCategory(String openid, CategoryRequest request);

    /**
     * Update category.
     */
    CategoryResponse updateCategory(String openid, Long id, CategoryRequest request);

    /**
     * Delete category.
     */
    void deleteCategory(String openid, Long id);

    /**
     * List payment methods (system + user).
     */
    List<PaymentMethodResponse> listPaymentMethods(String openid);

    /**
     * Create payment method.
     */
    PaymentMethodResponse createPaymentMethod(String openid, PaymentMethodRequest request);

    /**
     * Update payment method.
     */
    PaymentMethodResponse updatePaymentMethod(String openid, Long id, PaymentMethodRequest request);

    /**
     * Delete payment method.
     */
    void deletePaymentMethod(String openid, Long id);

    /**
     * List tags.
     */
    List<TagResponse> listTags(String openid);

    /**
     * Create tag.
     */
    TagResponse createTag(String openid, TagRequest request);

    /**
     * Export ledger entries for current book within time range.
     */
    List<LedgerEntryResponse> exportEntries(String openid, String type, Long categoryId, String startTime, String endTime);
}
