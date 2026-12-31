package com.example.musicserver.controller;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

/** 用户端与管理端可在同一浏览器登录，两个身份独立校验和退出。 */
@Component
@RequiredArgsConstructor
public class SessionAccess {
    static final String ADMIN = "adminName";
    static final String USER_ID = "musicUserId";
    private final HttpServletRequest request;

    private Object attribute(String key) {
        HttpSession session = request.getSession(false);
        return session == null ? null : session.getAttribute(key);
    }

    String requireAdmin() {
        if (attribute(ADMIN) instanceof String name) return name;
        throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "请先登录管理端");
    }

    int requireUser() {
        if (attribute(USER_ID) instanceof Integer id) return id;
        throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "请先登录");
    }

    void requireLogin() {
        if (attribute(ADMIN) == null) requireUser();
    }

    void requireOwner(Integer ownerId) {
        int userId = requireUser();
        if (ownerId == null || userId != ownerId)
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "无权操作其他用户的数据");
    }
}
