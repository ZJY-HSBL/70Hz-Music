package com.example.musicserver.service;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class SmsVerificationService {
    private final SendSms sender;
    private final SecureRandom random = new SecureRandom();
    private final Cache<String, String> codes =
            Caffeine.newBuilder().maximumSize(10000).expireAfterWrite(5, TimeUnit.MINUTES).build();

    public void send(String phone) {
        if (!sender.isConfigured()) throw new IllegalArgumentException("未配置阿里云短信服务，请使用账号登录");
        if (!phone.matches("[0-9]{11}")) throw new IllegalArgumentException("手机号格式不正确");
        String code = String.valueOf(100000 + random.nextInt(900000));
        if (codes.asMap().putIfAbsent(phone, code) != null)
            throw new IllegalArgumentException("验证码还未过期，请勿重复发送");
        boolean sent = false;
        try {
            sent = sender.sendSMS(phone, code);
            if (!sent) throw new IllegalArgumentException("发送失败");
        } finally {
            if (!sent) codes.asMap().remove(phone, code);
        }
    }

    public boolean verify(String phone, String code) {
        return codes.asMap().remove(phone, code);
    }
}
