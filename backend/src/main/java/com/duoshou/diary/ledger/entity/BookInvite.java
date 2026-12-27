package com.duoshou.diary.ledger.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@TableName("book_invites")
@Data
public class BookInvite {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long bookId;
    private Long inviterUserId;
    private String code;
    private String status;
    private LocalDateTime expiresAt;
    private LocalDateTime usedAt;
    private LocalDateTime createdAt;
}
