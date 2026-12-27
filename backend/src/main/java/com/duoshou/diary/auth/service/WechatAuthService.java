package com.duoshou.diary.auth.service;

import com.duoshou.diary.auth.dto.WechatCode2SessionResponse;
import com.duoshou.diary.auth.dto.WechatPhoneResponse;
import com.fasterxml.jackson.core.JsonProcessingException;

/**
 * WeChat mini-program auth service contract.
 */
public interface WechatAuthService {
    /**
     * Exchange login code for session info (openid).
     */
    WechatCode2SessionResponse code2session(String code) throws JsonProcessingException;

    /**
     * Fetch user phone number via code.
     */
    WechatPhoneResponse.PhoneInfo getPhoneNumber(String code) throws JsonProcessingException;
}
