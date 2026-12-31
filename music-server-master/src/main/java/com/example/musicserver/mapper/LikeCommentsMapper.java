package com.example.musicserver.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.musicserver.pojo.LikeComments;

import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LikeCommentsMapper extends BaseMapper<LikeComments> {

    List<LikeComments> findUserLikes(@Param("commId") int commId, @Param("userId") int userId);

    void addLikeCommend(@Param("commId") int commId, @Param("userId") int userId);

    void delLikeCommend(@Param("commId") int commId, @Param("userId") int userId);
}
