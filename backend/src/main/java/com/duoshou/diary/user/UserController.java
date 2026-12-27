package com.duoshou.diary.user;

import com.duoshou.diary.auth.dto.WechatPhoneRequest;
import com.duoshou.diary.auth.dto.WechatPhoneResponse;
import com.duoshou.diary.auth.service.WechatAuthService;
import com.duoshou.diary.common.ApiResponse;
import com.duoshou.diary.exception.ApiException;
import com.duoshou.diary.user.dto.UserProfileResponse;
import com.duoshou.diary.user.dto.UserProfileUpdateRequest;
import com.duoshou.diary.user.entity.User;
import com.duoshou.diary.user.service.UserService;
import com.fasterxml.jackson.core.JsonProcessingException;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/user")
public class UserController {
    @Autowired
    private UserService userService;
    @Autowired
    private WechatAuthService wechatAuthService;

    /**
     * 获取当前登录用户信息。
     */
    @GetMapping("/profile")
    public ApiResponse<UserProfileResponse> getProfile(Authentication authentication) {
        String openid = getOpenid(authentication);
        User user = userService.findOrCreateByOpenid(openid);
        return ApiResponse.ok(toResponse(user));
    }

    /**
     * 更新当前用户资料（昵称、头像、手机号、地区等）。
     */
    @PutMapping("/profile")
    public ApiResponse<UserProfileResponse> updateProfile(@Valid @RequestBody UserProfileUpdateRequest request,
                                                          Authentication authentication) {
        String openid = getOpenid(authentication);
        User update = new User();
        update.setNickname(request.getNickname());
        update.setAvatarUrl(request.getAvatarUrl());
        update.setPhone(request.getPhone());
        update.setGender(request.getGender());
        update.setCity(request.getCity());
        update.setProvince(request.getProvince());
        update.setCountry(request.getCountry());
        User saved = userService.updateProfile(openid, update);
        return ApiResponse.ok(toResponse(saved));
    }

    /**
     * 绑定手机号（小程序 getPhoneNumber code）。
     */
    @PostMapping("/phone")
    public ApiResponse<UserProfileResponse> bindPhone(@Valid @RequestBody WechatPhoneRequest request,
                                                      Authentication authentication) throws JsonProcessingException {
        String openid = getOpenid(authentication);
        WechatPhoneResponse.PhoneInfo phoneInfo = wechatAuthService.getPhoneNumber(request.getCode());
        User update = new User();
        update.setPhone(phoneInfo.getPhoneNumber());
        User saved = userService.updateProfile(openid, update);
        return ApiResponse.ok(toResponse(saved));
    }

    private String getOpenid(Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            throw new ApiException(401, "未登录");
        }
        return authentication.getName();
    }

    private UserProfileResponse toResponse(User user) {
        return new UserProfileResponse(
                user.getOpenid(),
                user.getNickname(),
                user.getAvatarUrl(),
                user.getPhone(),
                user.getGender(),
                user.getCity(),
                user.getProvince(),
                user.getCountry()
        );
    }
}
