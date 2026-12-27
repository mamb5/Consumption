package com.duoshou.diary.ledger.service;

import com.duoshou.diary.ledger.dto.BookCreateRequest;
import com.duoshou.diary.ledger.dto.BookCurrentRequest;
import com.duoshou.diary.ledger.dto.BookMemberRequest;
import com.duoshou.diary.ledger.dto.BookResponse;

import java.util.List;

public interface BookService {
    /**
     * 查询当前用户参与的账本列表。
     */
    List<BookResponse> listBooks(String openid);

    /**
     * 创建共享账本。
     */
    BookResponse createBook(String openid, BookCreateRequest request);

    /**
     * 获取当前账本（若为空则创建个人账本）。
     */
    BookResponse getCurrentBook(String openid);

    /**
     * 切换当前账本。
     */
    void setCurrentBook(String openid, BookCurrentRequest request);

    /**
     * 添加账本成员。
     */
    void addMember(String openid, Long bookId, BookMemberRequest request);

    /**
     * 判断用户是否为账本成员。
     */
    boolean isMember(String openid, Long bookId);

    /**
     * 确保存在个人账本并返回账本ID。
     */
    Long ensurePersonalBook(String openid);
}
