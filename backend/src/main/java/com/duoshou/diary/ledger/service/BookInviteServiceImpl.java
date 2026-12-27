package com.duoshou.diary.ledger.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.duoshou.diary.exception.ApiException;
import com.duoshou.diary.ledger.dto.BookInviteAcceptRequest;
import com.duoshou.diary.ledger.dto.BookInviteCreateResponse;
import com.duoshou.diary.ledger.entity.BookInvite;
import com.duoshou.diary.ledger.entity.BookMember;
import com.duoshou.diary.ledger.mapper.BookInviteMapper;
import com.duoshou.diary.ledger.mapper.BookMemberMapper;
import com.duoshou.diary.user.entity.User;
import com.duoshou.diary.user.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
public class BookInviteServiceImpl implements BookInviteService {
    private static final String STATUS_ACTIVE = "ACTIVE";
    private static final String STATUS_USED = "USED";
    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final int CODE_LENGTH = 8;
    private static final String CODE_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";

    @Autowired
    private BookInviteMapper inviteMapper;
    @Autowired
    private BookMemberMapper bookMemberMapper;
    @Autowired
    private UserService userService;

    @Override
    public BookInviteCreateResponse createInvite(String openid, Long bookId) {
        if (bookId == null) {
            throw new ApiException(400, "账本ID不能为空");
        }
        User user = userService.findOrCreateByOpenid(openid);
        BookMember member = bookMemberMapper.selectOne(new QueryWrapper<BookMember>()
                .eq("book_id", bookId)
                .eq("user_id", user.getId()));
        String role = member == null ? null : member.getRole();
        if (!"OWNER".equals(role) && !"ADMIN".equals(role)) {
            throw new ApiException(403, "无权限创建邀请");
        }

        String code = generateUniqueCode();
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime expiresAt = now.plusDays(7);

        BookInvite invite = new BookInvite();
        invite.setBookId(bookId);
        invite.setInviterUserId(user.getId());
        invite.setCode(code);
        invite.setStatus(STATUS_ACTIVE);
        invite.setExpiresAt(expiresAt);
        invite.setCreatedAt(now);
        inviteMapper.insert(invite);

        return new BookInviteCreateResponse(code, expiresAt.format(DATE_TIME));
    }

    @Override
    public void acceptInvite(String openid, BookInviteAcceptRequest request) {
        String code = request.getCode();
        BookInvite invite = inviteMapper.selectOne(new QueryWrapper<BookInvite>().eq("code", code));
        if (invite == null) {
            throw new ApiException(404, "邀请码不存在");
        }
        if (!STATUS_ACTIVE.equals(invite.getStatus())) {
            throw new ApiException(400, "邀请码已失效");
        }
        if (invite.getExpiresAt() != null && invite.getExpiresAt().isBefore(LocalDateTime.now())) {
            invite.setStatus("EXPIRED");
            inviteMapper.updateById(invite);
            throw new ApiException(400, "邀请码已过期");
        }

        User user = userService.findOrCreateByOpenid(openid);
        BookMember existing = bookMemberMapper.selectOne(new QueryWrapper<BookMember>()
                .eq("book_id", invite.getBookId())
                .eq("user_id", user.getId()));
        if (existing == null) {
            BookMember member = new BookMember();
            member.setBookId(invite.getBookId());
            member.setUserId(user.getId());
            member.setRole("MEMBER");
            member.setJoinedAt(LocalDateTime.now());
            bookMemberMapper.insert(member);
        }

        invite.setStatus(STATUS_USED);
        invite.setUsedAt(LocalDateTime.now());
        inviteMapper.updateById(invite);
    }

    private String generateUniqueCode() {
        SecureRandom random = new SecureRandom();
        String code;
        int retries = 0;
        do {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < CODE_LENGTH; i++) {
                sb.append(CODE_CHARS.charAt(random.nextInt(CODE_CHARS.length())));
            }
            code = sb.toString();
            retries++;
        } while (inviteMapper.selectOne(new QueryWrapper<BookInvite>().eq("code", code)) != null && retries < 5);
        return code;
    }
}
