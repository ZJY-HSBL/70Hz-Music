package com.example.musicserver.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.musicserver.mapper.AdminMapper;
import com.example.musicserver.pojo.Admin;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final AdminMapper adminMapper;
    private final PasswordService passwords;

    public boolean verifyPassword(String username, String password) {
        if (username == null || username.isBlank()) return false;
        Admin admin =
                adminMapper.selectOne(
                        new QueryWrapper<Admin>().eq("name", username).last("LIMIT 1"));
        return admin != null && passwords.matches(password, admin.getPassword());
    }
}
