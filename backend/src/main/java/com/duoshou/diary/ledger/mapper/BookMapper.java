package com.duoshou.diary.ledger.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.duoshou.diary.ledger.entity.Book;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface BookMapper extends BaseMapper<Book> {
}
