package com.duoshou.diary.auth.service;

import com.duoshou.diary.auth.dto.WechatAccessTokenResponse;
import com.duoshou.diary.auth.dto.WechatCode2SessionResponse;
import com.duoshou.diary.auth.dto.WechatPhoneResponse;
import com.duoshou.diary.exception.ApiException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.time.Instant;

@Service
public class WechatAuthServiceImpl implements WechatAuthService {
    @Autowired
    private RestTemplate restTemplate;
    @Value("${wechat.appid}")
    private String appId;
    @Value("${wechat.secret}")
    private String secret;
    @Value("${wechat.code2session-url}")
    private String code2sessionUrl;

    private String cachedAccessToken;
    private Instant accessTokenExpiresAt;

    @Override
    public WechatCode2SessionResponse code2session(String code) throws JsonProcessingException {
        String url = UriComponentsBuilder.fromHttpUrl(code2sessionUrl)
                .queryParam("appid", appId)
                .queryParam("secret", secret)
                .queryParam("js_code", code)
                .queryParam("grant_type", "authorization_code")
                .toUriString();

        String responseStr = restTemplate.getForObject(url, String.class);
        ObjectMapper objectMapper = new ObjectMapper();
        WechatCode2SessionResponse resp = objectMapper.readValue(responseStr, WechatCode2SessionResponse.class);

        if (resp == null) {
            throw new ApiException(500, "微信响应为空");
        }
        if (resp.getErrcode() != null && resp.getErrcode() != 0) {
            throw new ApiException(400, "微信登录失败: " + resp.getErrmsg());
        }
        if (resp.getOpenid() == null || resp.getOpenid().isBlank()) {
            throw new ApiException(400, "微信登录失败: openid为空");
        }
        return resp;
    }

    @Override
    public WechatPhoneResponse.PhoneInfo getPhoneNumber(String code) throws JsonProcessingException {
        String accessToken = getAccessToken();
        String url = UriComponentsBuilder
                .fromHttpUrl("https://api.weixin.qq.com/wxa/business/getuserphonenumber")
                .queryParam("access_token", accessToken)
                .toUriString();

        String responseStr = restTemplate.postForObject(url, new WechatPhoneRequestBody(code), String.class);
        ObjectMapper objectMapper = new ObjectMapper();
        WechatPhoneResponse resp = objectMapper.readValue(responseStr, WechatPhoneResponse.class);

        if (resp == null) {
            throw new ApiException(500, "微信响应为空");
        }
        if (resp.getErrcode() != null && resp.getErrcode() != 0) {
            throw new ApiException(400, "获取手机号失败: " + resp.getErrmsg());
        }
        if (resp.getPhone_info() == null || resp.getPhone_info().getPhoneNumber() == null) {
            throw new ApiException(400, "手机号为空");
        }
        return resp.getPhone_info();
    }

    private synchronized String getAccessToken() throws JsonProcessingException {
        if (cachedAccessToken != null && accessTokenExpiresAt != null
                && Instant.now().isBefore(accessTokenExpiresAt.minusSeconds(60))) {
            return cachedAccessToken;
        }
        String url = UriComponentsBuilder.fromHttpUrl("https://api.weixin.qq.com/cgi-bin/token")
                .queryParam("grant_type", "client_credential")
                .queryParam("appid", appId)
                .queryParam("secret", secret)
                .toUriString();

        String responseStr = restTemplate.getForObject(url, String.class);
        ObjectMapper objectMapper = new ObjectMapper();
        WechatAccessTokenResponse resp = objectMapper.readValue(responseStr, WechatAccessTokenResponse.class);
        if (resp == null) {
            throw new ApiException(500, "微信响应为空");
        }
        if (resp.getErrcode() != null && resp.getErrcode() != 0) {
            throw new ApiException(400, "获取access_token失败: " + resp.getErrmsg());
        }
        if (resp.getAccess_token() == null || resp.getAccess_token().isBlank()) {
            throw new ApiException(400, "access_token为空");
        }
        cachedAccessToken = resp.getAccess_token();
        int expiresIn = resp.getExpires_in() == null ? 7200 : resp.getExpires_in();
        accessTokenExpiresAt = Instant.now().plusSeconds(expiresIn);
        return cachedAccessToken;
    }

    private static class WechatPhoneRequestBody {
        private final String code;

        private WechatPhoneRequestBody(String code) {
            this.code = code;
        }

        public String getCode() { return code; }
    }
}
