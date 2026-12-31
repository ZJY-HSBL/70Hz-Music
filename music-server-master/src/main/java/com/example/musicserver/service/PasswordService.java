package com.example.musicserver.service;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class PasswordService {
    private static final String PREFIX = "{bcrypt}";
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public String encode(String password) {
        if (!StringUtils.hasText(password)
                || password.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException("密码不能为空或超过 72 个 UTF-8 字节");
        }
        return PREFIX + encoder.encode(password);
    }

    // 旧版演示库使用明文。只兼容读取，不在启动时批量重写已有数据。
    public boolean matches(String input, String stored) {
        if (!StringUtils.hasText(input) || !StringUtils.hasText(stored)) return false;
        if (!stored.startsWith(PREFIX)) return stored.equals(input);
        return encoder.matches(input, stored.substring(PREFIX.length()));
    }
}
