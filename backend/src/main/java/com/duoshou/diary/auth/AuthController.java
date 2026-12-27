package com.duoshou.diary.auth;

import com.duoshou.diary.auth.dto.RefreshTokenRequest;
import com.duoshou.diary.auth.dto.WechatLoginRequest;
import com.duoshou.diary.auth.dto.WechatLoginResponse;
import com.duoshou.diary.auth.service.JwtService;
import com.duoshou.diary.auth.service.WechatAuthService;
import com.duoshou.diary.common.ApiResponse;
import com.fasterxml.jackson.core.JsonProcessingException;
import io.jsonwebtoken.JwtException;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthController {
    @Autowired
    private WechatAuthService wechatAuthService;
    @Autowired
    private JwtService jwtService;

    /**
     * 小程序登录：用临时 code 换 openid 并生成访问/刷新 token。
     */
    @PostMapping("/wechat-login")
    public ApiResponse<WechatLoginResponse> wechatLogin(@Valid @RequestBody WechatLoginRequest request) throws JsonProcessingException {
        String openid = wechatAuthService.code2session(request.getCode()).getOpenid();
        String accessToken = jwtService.generateAccessToken(openid);
        String refreshToken = jwtService.generateRefreshToken(openid);

        WechatLoginResponse resp = new WechatLoginResponse(
                openid,
                accessToken,
                refreshToken,
                jwtService.getAccessExpireSeconds(),
                jwtService.getRefreshExpireSeconds()
        );
        return ApiResponse.ok(resp);
    }

    /**
     * 刷新访问令牌。
     */
    @PostMapping("/refresh")
    public ApiResponse<WechatLoginResponse> refresh(@Valid @RequestBody RefreshTokenRequest request) {
        try {
            String openid = jwtService.getSubjectFromToken(request.getRefreshToken());
            String accessToken = jwtService.generateAccessToken(openid);
            String refreshToken = jwtService.generateRefreshToken(openid);
            WechatLoginResponse resp = new WechatLoginResponse(
                    openid,
                    accessToken,
                    refreshToken,
                    jwtService.getAccessExpireSeconds(),
                    jwtService.getRefreshExpireSeconds()
            );
            return ApiResponse.ok(resp);
        } catch (JwtException ex) {
            return ApiResponse.error(401, "refresh token无效或已过期");
        }
    }
}
