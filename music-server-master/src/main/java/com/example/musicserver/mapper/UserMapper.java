package com.example.musicserver.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.musicserver.pojo.User;

import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserMapper extends BaseMapper<User> {

    List<User> queryAllUser(@Param("startIndex") int startIndex, @Param("pageSize") int pageSize);

    int countOfUser();

    User userById(int userId);

    int register(User user);

    User findByAccount(@Param("account") String account);

    User loginPhone(String userPhone);

    int userByPhone(String userPhone);

    int userByAccount(String account);

    void putUser(User user);

    List<User> queryUserByName(String userName);

    void delUser(int userId);

    @Select("SELECT user_id FROM user WHERE user_id = #{id} FOR UPDATE")
    Integer lockUser(@Param("id") int id);
}
