package com.duoshou.diary.ledger.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@TableName("ledger_entry_tags")
@Data
public class LedgerEntryTag {
    private Long entryId;
    private Long tagId;
}
