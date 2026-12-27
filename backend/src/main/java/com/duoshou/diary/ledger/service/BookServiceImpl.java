package com.duoshou.diary.ledger.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.duoshou.diary.exception.ApiException;
import com.duoshou.diary.ledger.dto.BookCreateRequest;
import com.duoshou.diary.ledger.dto.BookCurrentRequest;
import com.duoshou.diary.ledger.dto.BookMemberRequest;
import com.duoshou.diary.ledger.dto.BookResponse;
import com.duoshou.diary.ledger.entity.Book;
import com.duoshou.diary.ledger.entity.BookMember;
import com.duoshou.diary.ledger.entity.LedgerEntry;
import com.duoshou.diary.ledger.mapper.BookMapper;
import com.duoshou.diary.ledger.mapper.BookMemberMapper;
import com.duoshou.diary.ledger.mapper.LedgerEntryMapper;
import com.duoshou.diary.user.entity.User;
import com.duoshou.diary.user.mapper.UserMapper;
import com.duoshou.diary.user.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class BookServiceImpl implements BookService {
    @Autowired
    private BookMapper bookMapper;
    @Autowired
    private BookMemberMapper bookMemberMapper;
    @Autowired
    private LedgerEntryMapper ledgerEntryMapper;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private UserService userService;

    @Override
    public List<BookResponse> listBooks(String openid) {
        User user = getUser(openid);
        List<BookMember> members = bookMemberMapper.selectList(
                new QueryWrapper<BookMember>().eq("user_id", user.getId())
        );
        return members.stream().map(member -> {
            Book book = bookMapper.selectById(member.getBookId());
            if (book == null) return null;
            return new BookResponse(book.getId(), book.getName(), book.getType(), member.getRole());
        }).filter(Objects::nonNull).collect(Collectors.toList());
    }

    @Override
    public BookResponse createBook(String openid, BookCreateRequest request) {
        User user = getUser(openid);
        Book book = new Book();
        book.setOwnerUserId(user.getId());
        book.setName(request.getName());
        book.setType(request.getType() == null ? "SHARED" : request.getType());
        book.setCreatedAt(LocalDateTime.now());
        book.setUpdatedAt(LocalDateTime.now());
        bookMapper.insert(book);

        BookMember member = new BookMember();
        member.setBookId(book.getId());
        member.setUserId(user.getId());
        member.setRole("OWNER");
        member.setJoinedAt(LocalDateTime.now());
        bookMemberMapper.insert(member);

        user.setCurrentBookId(book.getId());
        user.setUpdatedAt(LocalDateTime.now());
        userMapper.updateById(user);

        return new BookResponse(book.getId(), book.getName(), book.getType(), "OWNER");
    }

    @Override
    public BookResponse getCurrentBook(String openid) {
        User user = getUser(openid);
        Long currentId = user.getCurrentBookId();
        if (currentId == null) {
            currentId = ensurePersonalBook(openid);
            user = getUser(openid);
        }
        Book book = bookMapper.selectById(currentId);
        if (book == null) {
            throw new ApiException(404, "账本不存在");
        }
        if ("PERSONAL".equalsIgnoreCase(book.getType())) {
            seedDemoEntriesIfNeeded(book.getId(), user.getId());
        }
        String role = getMemberRole(user.getId(), currentId);
        return new BookResponse(book.getId(), book.getName(), book.getType(), role);
    }

    @Override
    public void setCurrentBook(String openid, BookCurrentRequest request) {
        User user = getUser(openid);
        Long bookId = request.getBookId();
        if (!isMember(openid, bookId)) {
            throw new ApiException(403, "无权限切换该账本");
        }
        user.setCurrentBookId(bookId);
        user.setUpdatedAt(LocalDateTime.now());
        userMapper.updateById(user);
    }

    @Override
    public void addMember(String openid, Long bookId, BookMemberRequest request) {
        User operator = getUser(openid);
        String role = getMemberRole(operator.getId(), bookId);
        if (!"OWNER".equals(role) && !"ADMIN".equals(role)) {
            throw new ApiException(403, "无权限添加成员");
        }
        User target = userMapper.selectOne(new QueryWrapper<User>().eq("openid", request.getOpenid()));
        if (target == null) {
            throw new ApiException(404, "用户不存在");
        }
        BookMember existing = bookMemberMapper.selectOne(
                new QueryWrapper<BookMember>()
                        .eq("book_id", bookId)
                        .eq("user_id", target.getId())
        );
        if (existing != null) {
            return;
        }
        BookMember member = new BookMember();
        member.setBookId(bookId);
        member.setUserId(target.getId());
        member.setRole(request.getRole() == null ? "MEMBER" : request.getRole());
        member.setJoinedAt(LocalDateTime.now());
        bookMemberMapper.insert(member);
    }

    @Override
    public boolean isMember(String openid, Long bookId) {
        User user = getUser(openid);
        BookMember member = bookMemberMapper.selectOne(
                new QueryWrapper<BookMember>()
                        .eq("book_id", bookId)
                        .eq("user_id", user.getId())
        );
        return member != null;
    }

    @Override
    public Long ensurePersonalBook(String openid) {
        User user = getUser(openid);
        Book personalBook = bookMapper.selectOne(
                new QueryWrapper<Book>()
                        .eq("owner_user_id", user.getId())
                        .eq("type", "PERSONAL")
        );
        if (personalBook != null) {
            BookMember existing = bookMemberMapper.selectOne(
                    new QueryWrapper<BookMember>()
                            .eq("book_id", personalBook.getId())
                            .eq("user_id", user.getId())
            );
            if (existing == null) {
                BookMember member = new BookMember();
                member.setBookId(personalBook.getId());
                member.setUserId(user.getId());
                member.setRole("OWNER");
                member.setJoinedAt(LocalDateTime.now());
                bookMemberMapper.insert(member);
            }
            user.setCurrentBookId(personalBook.getId());
            user.setUpdatedAt(LocalDateTime.now());
            userMapper.updateById(user);
            seedDemoEntriesIfNeeded(personalBook.getId(), user.getId());
            return personalBook.getId();
        }
        Book book = new Book();
        book.setOwnerUserId(user.getId());
        book.setName("我的账本");
        book.setType("PERSONAL");
        book.setCreatedAt(LocalDateTime.now());
        book.setUpdatedAt(LocalDateTime.now());
        bookMapper.insert(book);

        BookMember member = new BookMember();
        member.setBookId(book.getId());
        member.setUserId(user.getId());
        member.setRole("OWNER");
        member.setJoinedAt(LocalDateTime.now());
        bookMemberMapper.insert(member);

        user.setCurrentBookId(book.getId());
        user.setUpdatedAt(LocalDateTime.now());
        userMapper.updateById(user);
        seedDemoEntriesIfNeeded(book.getId(), user.getId());
        return book.getId();
    }

    private void seedDemoEntriesIfNeeded(Long bookId, Long userId) {
        Long count = ledgerEntryMapper.selectCount(
                new QueryWrapper<LedgerEntry>()
                        .eq("book_id", bookId)
                        .isNull("deleted_at")
        );
        if (count != null && count > 0) {
            return;
        }
        LocalDateTime now = LocalDateTime.now();
        LedgerEntry entry1 = new LedgerEntry();
        entry1.setBookId(bookId);
        entry1.setUserId(userId);
        entry1.setType("EXPENSE");
        entry1.setCategoryId(1L);
        entry1.setPaymentMethodId(2L);
        entry1.setAmount(new BigDecimal("35.50"));
        entry1.setCurrency("CNY");
        entry1.setOccurredAt(now.minusDays(1));
        entry1.setNote("午餐");
        entry1.setMerchant("轻食店");
        entry1.setCreatedAt(now);
        entry1.setUpdatedAt(now);
        ledgerEntryMapper.insert(entry1);

        LedgerEntry entry2 = new LedgerEntry();
        entry2.setBookId(bookId);
        entry2.setUserId(userId);
        entry2.setType("EXPENSE");
        entry2.setCategoryId(3L);
        entry2.setPaymentMethodId(3L);
        entry2.setAmount(new BigDecimal("128.00"));
        entry2.setCurrency("CNY");
        entry2.setOccurredAt(now.minusDays(2));
        entry2.setNote("衣服");
        entry2.setMerchant("商场");
        entry2.setCreatedAt(now);
        entry2.setUpdatedAt(now);
        ledgerEntryMapper.insert(entry2);

        LedgerEntry entry3 = new LedgerEntry();
        entry3.setBookId(bookId);
        entry3.setUserId(userId);
        entry3.setType("INCOME");
        entry3.setCategoryId(11L);
        entry3.setPaymentMethodId(4L);
        entry3.setAmount(new BigDecimal("8000.00"));
        entry3.setCurrency("CNY");
        entry3.setOccurredAt(now.minusDays(3));
        entry3.setNote("工资");
        entry3.setMerchant("公司");
        entry3.setCreatedAt(now);
        entry3.setUpdatedAt(now);
        ledgerEntryMapper.insert(entry3);
    }

    private String getMemberRole(Long userId, Long bookId) {
        BookMember member = bookMemberMapper.selectOne(
                new QueryWrapper<BookMember>()
                        .eq("book_id", bookId)
                        .eq("user_id", userId)
        );
        return member == null ? null : member.getRole();
    }

    private User getUser(String openid) {
        User user = userService.findOrCreateByOpenid(openid);
        if (user == null) {
            throw new ApiException(404, "用户不存在");
        }
        return user;
    }
}
