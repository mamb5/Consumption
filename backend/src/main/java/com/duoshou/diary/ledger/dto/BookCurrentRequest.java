package com.duoshou.diary.ledger.dto;

import jakarta.validation.constraints.NotNull;

public class BookCurrentRequest {
    @NotNull
    private Long bookId;

    public Long getBookId() { return bookId; }
    public void setBookId(Long bookId) { this.bookId = bookId; }
}
