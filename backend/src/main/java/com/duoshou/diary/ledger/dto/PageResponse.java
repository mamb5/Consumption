package com.duoshou.diary.ledger.dto;

import java.util.List;

public class PageResponse<T> {
    private List<T> records;
    private long total;
    private long page;
    private long size;

    public PageResponse(List<T> records, long total, long page, long size) {
        this.records = records;
        this.total = total;
        this.page = page;
        this.size = size;
    }

    public List<T> getRecords() { return records; }
    public long getTotal() { return total; }
    public long getPage() { return page; }
    public long getSize() { return size; }
}
