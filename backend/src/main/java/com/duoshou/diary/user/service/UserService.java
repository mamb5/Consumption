package com.duoshou.diary.user.service;

import com.duoshou.diary.user.entity.User;

/**
 * User domain service interface.
 */
public interface UserService {
    /**
     * Find user by openid; create if not exists.
     */
    User findOrCreateByOpenid(String openid);

    /**
     * Update profile fields for current user.
     */
    User updateProfile(String openid, User update);
}
