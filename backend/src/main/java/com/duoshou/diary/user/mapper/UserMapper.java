package com.duoshou.diary.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.duoshou.diary.user.entity.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<User> {
}
