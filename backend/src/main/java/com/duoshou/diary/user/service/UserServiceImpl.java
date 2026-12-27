package com.duoshou.diary.user.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.duoshou.diary.user.entity.User;
import com.duoshou.diary.user.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class UserServiceImpl implements UserService {
    @Autowired
    private UserMapper userMapper;

    /**
     * Find user by openid; create one if not exists.
     */
    @Override
    public User findOrCreateByOpenid(String openid) {
        User user = userMapper.selectOne(new QueryWrapper<User>().eq("openid", openid));
        if (user != null) {
            return user;
        }
        User created = new User();
        created.setOpenid(openid);
        LocalDateTime now = LocalDateTime.now();
        created.setCreatedAt(now);
        created.setUpdatedAt(now);
        userMapper.insert(created);
        return created;
    }

    /**
     * Update profile fields that are provided (non-null).
     */
    @Override
    public User updateProfile(String openid, User update) {
        User existing = findOrCreateByOpenid(openid);
        if (update.getNickname() != null) {
            existing.setNickname(update.getNickname());
        }
        if (update.getAvatarUrl() != null) {
            existing.setAvatarUrl(update.getAvatarUrl());
        }
        if (update.getPhone() != null) {
            existing.setPhone(update.getPhone());
        }
        if (update.getGender() != null) {
            existing.setGender(update.getGender());
        }
        if (update.getCity() != null) {
            existing.setCity(update.getCity());
        }
        if (update.getProvince() != null) {
            existing.setProvince(update.getProvince());
        }
        if (update.getCountry() != null) {
            existing.setCountry(update.getCountry());
        }
        existing.setUpdatedAt(LocalDateTime.now());
        userMapper.updateById(existing);
        return existing;
    }
}
