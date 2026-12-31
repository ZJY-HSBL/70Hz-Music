package com.example.musicserver.controller;

import com.example.musicserver.service.AdminService;
import com.example.musicserver.service.DashboardService;
import com.example.musicserver.utils.AdminResponse;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequiredArgsConstructor
public class AdminController {
    private final AdminService admins;
    private final SessionAccess access;
    private final DashboardService dashboard;

    public record Credentials(String name, String password) {}

    public record LoginResponse(int code, String message) {}

    @PostMapping("/admin/login")
    public LoginResponse login(@RequestBody Credentials credentials, HttpServletRequest request) {
        if (!admins.verifyPassword(credentials.name(), credentials.password()))
            return new LoginResponse(0, "用户名或密码错误");
        request.getSession().setAttribute(SessionAccess.ADMIN, credentials.name());
        request.changeSessionId();
        return new LoginResponse(1, "登录成功");
    }

    @GetMapping("/admin/session")
    public AdminResponse<String> session() {
        return AdminResponse.data(access.requireAdmin());
    }

    @GetMapping("/admin/dashboard")
    public AdminResponse<DashboardService.Overview> dashboard() {
        access.requireAdmin();
        return AdminResponse.data(dashboard.overview());
    }

    @PostMapping("/admin/logout")
    public AdminResponse<Void> logout(HttpServletRequest request) {
        var session = request.getSession(false);
        if (session != null) {
            session.removeAttribute(SessionAccess.ADMIN);
            request.changeSessionId();
        }
        return AdminResponse.success("已退出管理端");
    }
}
