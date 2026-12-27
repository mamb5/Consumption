package com.duoshou.diary.ledger.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@TableName("categories")
@Data
public class Category {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String type;
    private String name;
    private String icon;
    private String color;
    private Integer sortOrder;
    private Integer isSystem;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
