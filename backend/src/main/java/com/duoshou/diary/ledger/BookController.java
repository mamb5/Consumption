package com.duoshou.diary.ledger;

import com.duoshou.diary.common.ApiResponse;
import com.duoshou.diary.exception.ApiException;
import com.duoshou.diary.ledger.dto.BookCreateRequest;
import com.duoshou.diary.ledger.dto.BookCurrentRequest;
import com.duoshou.diary.ledger.dto.BookMemberRequest;
import com.duoshou.diary.ledger.dto.BookResponse;
import com.duoshou.diary.ledger.dto.BookInviteAcceptRequest;
import com.duoshou.diary.ledger.dto.BookInviteCreateResponse;
import com.duoshou.diary.ledger.service.BookService;
import com.duoshou.diary.ledger.service.BookInviteService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/books")
public class BookController {
    @Autowired
    private BookService bookService;
    @Autowired
    private BookInviteService bookInviteService;

    /**
     * 获取当前用户可见的账本列表（个人/共享）。
     */
    @GetMapping
    public ApiResponse<List<BookResponse>> listBooks(Authentication authentication) {
        String openid = getOpenid(authentication);
        return ApiResponse.ok(bookService.listBooks(openid));
    }

    /**
     * 创建共享账本。
     */
    @PostMapping
    public ApiResponse<BookResponse> createBook(@Valid @RequestBody BookCreateRequest request,
                                                Authentication authentication) {
        String openid = getOpenid(authentication);
        return ApiResponse.ok(bookService.createBook(openid, request));
    }

    /**
     * 获取当前账本。
     */
    @GetMapping("/current")
    public ApiResponse<BookResponse> getCurrentBook(Authentication authentication) {
        String openid = getOpenid(authentication);
        return ApiResponse.ok(bookService.getCurrentBook(openid));
    }

    /**
     * 切换当前账本。
     */
    @PutMapping("/current")
    public ApiResponse<Void> setCurrentBook(@Valid @RequestBody BookCurrentRequest request,
                                            Authentication authentication) {
        String openid = getOpenid(authentication);
        bookService.setCurrentBook(openid, request);
        return ApiResponse.ok(null);
    }

    /**
     * 添加账本成员。
     */
    @PostMapping("/{bookId}/members")
    public ApiResponse<Void> addMember(@PathVariable Long bookId,
                                       @Valid @RequestBody BookMemberRequest request,
                                       Authentication authentication) {
        String openid = getOpenid(authentication);
        bookService.addMember(openid, bookId, request);
        return ApiResponse.ok(null);
    }

    /**
     * 生成邀请链接/邀请码。
     */
    @PostMapping("/{bookId}/invites")
    public ApiResponse<BookInviteCreateResponse> createInvite(@PathVariable Long bookId,
                                                              Authentication authentication) {
        String openid = getOpenid(authentication);
        return ApiResponse.ok(bookInviteService.createInvite(openid, bookId));
    }

    /**
     * 使用邀请码加入账本。
     */
    @PostMapping("/invites/accept")
    public ApiResponse<Void> acceptInvite(@Valid @RequestBody BookInviteAcceptRequest request,
                                          Authentication authentication) {
        String openid = getOpenid(authentication);
        bookInviteService.acceptInvite(openid, request);
        return ApiResponse.ok(null);
    }

    private String getOpenid(Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            throw new ApiException(401, "未登录");
        }
        return authentication.getName();
    }
}
