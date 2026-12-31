package com.example.musicserver.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.musicserver.pojo.*;
import com.example.musicserver.pojo.User;
import com.example.musicserver.service.UserService;
import com.example.musicserver.utils.AdminResponse;
import com.example.musicserver.utils.Pagination;
import com.example.musicserver.utils.Result;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/user")
public class UserController {

    private final UserService userService;

    private final SessionAccess access;

    @GetMapping("/allUser")
    public Result<?> queryUsers(
            @RequestParam("pageNum") int pageNum, @RequestParam("pageSize") int pageSize) {
        access.requireAdmin();
        List<User> userList =
                userService.queryAllUser(Pagination.offset(pageNum, pageSize), pageSize);
        int count = userService.countOfUser();

        return Result.page(userList, count);
    }

    @GetMapping("/userById")
    public Result<?> userById(@RequestParam("userId") int userId) {
        User user = userService.userById(userId);
        return Result.success(user);
    }

    @GetMapping("/userByAccount")
    public Result<?> userByAccount(@RequestParam("account") String account) {
        int count = userService.userByAccount(account);
        if (count > 0) {
            return Result.error("107", "此账号已存在！");
        } else {
            return Result.success();
        }
    }

    @GetMapping("/userByPhone")
    public Result<?> userByPhone(@RequestParam("userPhone") String userPhone) {
        int count = userService.userByPhone(userPhone);
        if (count > 0) {
            return Result.error("107", "此手机号已被绑定！");
        } else {
            return Result.success();
        }
    }

    @GetMapping("/userByName")
    public Result<?> userByName(@RequestParam("userName") String userName) {
        List<User> list = userService.queryUserByName(userName);
        return Result.success(list);
    }

    @PostMapping("/register")
    public Result<Void> register(@RequestBody User user) {
        userService.register(user);
        return Result.success();
    }

    @PostMapping("/addUser")
    public AdminResponse<Void> addUser(@RequestBody User user) {
        access.requireAdmin();
        userService.addUser(user);
        return AdminResponse.success("添加成功");
    }

    @GetMapping("/allUserPage")
    public AdminResponse<IPage<User>> selectAllUserPage(
            int pageSize, int pageNum, String username) {
        access.requireAdmin();
        return AdminResponse.page(userService.selectAllUserPage(pageSize, pageNum, username));
    }

    @GetMapping("/getAllUser")
    public AdminResponse<List<User>> getAllUser() {
        access.requireAdmin();
        return AdminResponse.list(userService.selectAllUser());
    }

    @GetMapping("/deleteAUser")
    public AdminResponse<Void> deleteAUser(int id) {
        access.requireAdmin();
        userService.deleteAUser(id);
        return AdminResponse.success("删除成功");
    }

    @PutMapping("/putUser")
    public Result<?> putUser(@RequestBody User user) {
        access.requireOwner(user.getUserId());

        userService.putUser(user);
        return Result.success();
    }

    @PostMapping("/updateUserInfo")
    public AdminResponse<Void> updateUserInfo(@RequestBody User user) {
        access.requireAdmin();
        userService.updateUser(user);
        return AdminResponse.success("修改成功");
    }

    @GetMapping("/selectInfoById")
    public AdminResponse<User> selectInfoById(int id) {
        access.requireAdmin();
        User user = userService.selectUserById(id);
        return user == null ? AdminResponse.failure("未找到记录") : AdminResponse.data(user);
    }

    @DeleteMapping("/delUser/{id}")
    public Result<Void> delUser(@PathVariable int id) {
        access.requireAdmin();
        userService.deleteAUser(id);
        return Result.success();
    }

    public record ModelSelection(String model) {}

    @PostMapping("/model")
    public AdminResponse<Void> updateModel(@RequestBody ModelSelection selection) {
        User change = new User();
        change.setUserId(access.requireUser());
        if (selection.model() == null || selection.model().isBlank())
            throw new IllegalArgumentException("请选择情景模式");
        change.setModel(selection.model());
        userService.updateUser(change);
        return AdminResponse.success("设置成功");
    }
}
