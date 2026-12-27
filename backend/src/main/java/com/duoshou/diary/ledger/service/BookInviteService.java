package com.duoshou.diary.ledger.service;

import com.duoshou.diary.ledger.dto.BookInviteAcceptRequest;
import com.duoshou.diary.ledger.dto.BookInviteCreateResponse;

public interface BookInviteService {
    /**
     * 创建账本邀请（仅OWNER/ADMIN可创建）。
     */
    BookInviteCreateResponse createInvite(String openid, Long bookId);

    /**
     * 使用邀请码加入账本。
     */
    void acceptInvite(String openid, BookInviteAcceptRequest request);
}
