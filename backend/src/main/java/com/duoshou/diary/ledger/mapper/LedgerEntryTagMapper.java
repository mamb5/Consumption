package com.duoshou.diary.ledger.mapper;

import com.duoshou.diary.ledger.entity.Tag;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface LedgerEntryTagMapper {
    @Insert("INSERT INTO ledger_entry_tags(entry_id, tag_id) VALUES(#{entryId}, #{tagId})")
    int insert(@Param("entryId") Long entryId, @Param("tagId") Long tagId);

    @Delete("DELETE FROM ledger_entry_tags WHERE entry_id = #{entryId}")
    int deleteByEntryId(@Param("entryId") Long entryId);

    @Select("SELECT t.id, t.name FROM tags t JOIN ledger_entry_tags let ON t.id = let.tag_id WHERE let.entry_id = #{entryId}")
    List<Tag> selectTagsByEntryId(@Param("entryId") Long entryId);
}
