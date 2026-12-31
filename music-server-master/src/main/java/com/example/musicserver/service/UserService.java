package com.example.musicserver.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.musicserver.mapper.CommentsMapper;
import com.example.musicserver.mapper.ListsMapper;
import com.example.musicserver.mapper.UserMapper;
import com.example.musicserver.pojo.Comments;
import com.example.musicserver.pojo.Lists;
import com.example.musicserver.pojo.User;
import com.example.musicserver.utils.Pagination;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {
    private final ListsMapper listsMapper;
    private final CommentsMapper commentsMapper;

    private final UserMapper userMapper;
    private final PasswordService passwords;

    public List<User> queryAllUser(int startIndex, int pageSize) {
        return userMapper.queryAllUser(startIndex, pageSize);
    }

    public List<User> queryUserByName(String userName) {
        return userMapper.queryUserByName(userName);
    }

    public User loginPhone(String userPhone) {
        return userMapper.loginPhone(userPhone);
    }

    public int userByPhone(String userPhone) {
        return userMapper.userByPhone(userPhone);
    }

    public int userByAccount(String account) {
        return userMapper.userByAccount(account);
    }

    public int countOfUser() {
        return userMapper.countOfUser();
    }

    public User userById(int userId) {
        return userMapper.userById(userId);
    }

    public User selectUserById(Integer id) {
        return userMapper.selectById(id);
    }

    @Transactional
    public void register(User user) {
        requireNewAccount(user);
        user.setPassword(passwords.encode(user.getPassword()));
        userMapper.register(user);
        listsMapper.addLists(Lists.favoritesFor(user.getUserId()));
    }

    private void requireNewAccount(User user) {
        if (!StringUtils.hasText(user.getAccount()) || !StringUtils.hasText(user.getPassword())) {
            throw new IllegalArgumentException("账号和密码不能为空");
        }
        if (userMapper.userByAccount(user.getAccount()) > 0)
            throw new IllegalArgumentException("此账号已存在");
        if (StringUtils.hasText(user.getUserPhone())
                && userMapper.userByPhone(user.getUserPhone()) > 0)
            throw new IllegalArgumentException("此手机号已被绑定");
    }

    public User login(String account, String password) {
        if (!StringUtils.hasText(account)) return null;
        User user = userMapper.findByAccount(account);
        return user != null && passwords.matches(password, user.getPassword()) ? user : null;
    }

    public void putUser(User user) {
        userMapper.putUser(user);
    }

    @Transactional
    public void addUser(User user) {
        requireNewAccount(user);
        if (StringUtils.hasText(user.getUserName())
                && userMapper.selectCount(
                                new QueryWrapper<User>().eq("user_name", user.getUserName()))
                        > 0) throw new IllegalArgumentException("用户名称已被使用");
        user.setPassword(passwords.encode(user.getPassword()));
        user.setUserId(null);
        userMapper.insert(user);
        listsMapper.addLists(Lists.favoritesFor(user.getUserId()));
    }

    public IPage<User> selectAllUserPage(int pageSize, int pageNum, String username) {
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        if (username != null && !username.equals("")) {
            queryWrapper.like("user_name", username);
        }
        return userMapper.selectPage(Pagination.of(pageNum, pageSize), queryWrapper);
    }

    public List<User> selectAllUser() {
        return userMapper.selectList(null);
    }

    public void updateUser(User user) {
        Assert.notNull(user.getUserId(), "缺少用户 ID");
        user.setPassword(
                StringUtils.hasText(user.getPassword())
                        ? passwords.encode(user.getPassword())
                        : null);
        Assert.isTrue(userMapper.updateById(user) == 1, "用户不存在");
    }

    @Transactional
    public void deleteAUser(Integer id) {
        Assert.isTrue(id != null && id > 0 && userMapper.deleteById(id) == 1, "用户不存在");
        commentsMapper.delete(new QueryWrapper<Comments>().eq("comm_userid", id));
        listsMapper.delete(new QueryWrapper<Lists>().eq("list_userid", id));
    }
}
