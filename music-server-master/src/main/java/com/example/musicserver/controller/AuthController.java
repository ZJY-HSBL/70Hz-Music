package com.example.musicserver.controller;

import com.example.musicserver.pojo.Song;
import com.example.musicserver.pojo.User;
import com.example.musicserver.service.*;
import com.example.musicserver.utils.Result;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.*;

import java.util.List;

import jakarta.servlet.http.*;

@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class AuthController {
    private static final String VERIFIED_PHONE = "verifiedPhone";
    private final UserService users;
    private final SongService songs;
    private final SmsVerificationService sms;

    public record Credentials(String account, String password) {}

    public record Profile(User user, List<Song> list) {}

    private record Verification(String phone, long expiresAt) {}

    @PostMapping("/login")
    public Result<Profile> login(@RequestBody Credentials credentials, HttpServletRequest request) {
        User user = users.login(credentials.account(), credentials.password());
        if (user == null) return Result.error("104", "用户名或密码错误");
        signIn(user, request);
        return profile(user);
    }

    /** 旧客户端兼容入口。新版客户端仅用 POST 传入登录凭据。 */
    @GetMapping("/login")
    public Result<Profile> legacyLogin(
            @RequestParam(defaultValue = "") String account,
            @RequestParam(defaultValue = "") String password,
            HttpServletRequest request) {
        if (account.isEmpty() && password.isEmpty()) return session(request);
        return login(new Credentials(account, password), request);
    }

    @GetMapping("/session")
    public Result<Profile> session(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        Integer id = session == null ? null : (Integer) session.getAttribute(SessionAccess.USER_ID);
        User user = id == null ? null : users.userById(id);
        return user == null ? Result.error("105", "请重新登录") : profile(user);
    }

    private Result<Profile> profile(User user) {
        return Result.success(new Profile(user, songs.querySongOfUser(user.getUserId())));
    }

    private void signIn(User user, HttpServletRequest request) {
        request.getSession().setAttribute(SessionAccess.USER_ID, user.getUserId());
        request.changeSessionId();
    }

    @PostMapping("/sendSMS/{phone}")
    public Result<Void> sendSMS(@PathVariable String phone) {
        sms.send(phone);
        return Result.success();
    }

    @PostMapping("/validSMS")
    public Result<Void> verify(
            @RequestParam String userPhone, @RequestParam String code, HttpSession session) {
        if (!sms.verify(userPhone, code)) return Result.error("106", "验证码错误或已失效");
        session.setAttribute(
                VERIFIED_PHONE, new Verification(userPhone, System.currentTimeMillis() + 60000));
        return Result.success();
    }

    @GetMapping("/loginPhone")
    public Result<User> loginPhone(@RequestParam String userPhone, HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        Verification proof =
                session == null ? null : (Verification) session.getAttribute(VERIFIED_PHONE);
        if (proof == null
                || proof.expiresAt() < System.currentTimeMillis()
                || !userPhone.equals(proof.phone())) return Result.error("106", "请先验证手机号");
        session.removeAttribute(VERIFIED_PHONE);
        User user = users.loginPhone(userPhone);
        if (user == null) return Result.error("104", "账号不存在");
        signIn(user, request);
        return Result.success(user);
    }

    @GetMapping("/logout")
    public Result<Void> logout(HttpServletRequest request, HttpServletResponse response) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.removeAttribute(SessionAccess.USER_ID);
            session.removeAttribute(VERIFIED_PHONE);
            request.changeSessionId();
        }
        // 清除旧版客户端在 /user 下写入的明文凭据。
        for (String name : List.of("account", "password", "userPhone")) {
            Cookie cookie = new Cookie(name, "");
            cookie.setPath("/user");
            cookie.setMaxAge(0);
            response.addCookie(cookie);
        }
        return Result.success();
    }
}
