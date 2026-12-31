package com.example.musicserver.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.musicserver.pojo.Comments;

import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CommentsMapper extends BaseMapper<Comments> {

    List<Comments> queryComments(
            @Param("commTargetId") int commTargetId,
            @Param("commType") int commType,
            @Param("viewerId") Integer viewerId);

    @Select("SELECT comm_userid FROM comments WHERE comm_id = #{id} FOR UPDATE")
    Integer lockAuthor(@Param("id") int id);

    int countOfComments(@Param("commType") int commType);

    void addComm(Comments comments);

    void addLikeComm(Integer commId);

    void delLikeComm(Integer commId);
}
