package com.example.musicserver.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.musicserver.mapper.CommentsMapper;
import com.example.musicserver.mapper.LikeCommentsMapper;
import com.example.musicserver.pojo.*;
import com.example.musicserver.pojo.LikeComments;
import com.example.musicserver.utils.Pagination;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CommentsService {
    private final LikeCommentsMapper likeCommentsMapper;

    private final CommentsMapper commentsMapper;

    public List<Comments> queryComments(int targetId, int type, Integer viewerId) {
        return commentsMapper.queryComments(targetId, type, viewerId);
    }

    public int countOfComments(int commType) {
        return commentsMapper.countOfComments(commType);
    }

    public void addComm(Comments comments) {
        Assert.hasText(comments.getCommDetails(), "评论不能为空");
        commentsMapper.addComm(comments);
    }

    @Transactional
    public void deleteOwnComment(int id, int userId) {
        Assert.isTrue(Integer.valueOf(userId).equals(commentsMapper.lockAuthor(id)), "只能删除自己的评论");
        deleteComm(id);
    }

    /** 对同一条评论串行修改，重复请求保持原有点赞状态。 */
    @Transactional
    public void setLike(int id, int userId, boolean liked) {
        Assert.notNull(commentsMapper.lockAuthor(id), "评论不存在");
        boolean exists = !likeCommentsMapper.findUserLikes(id, userId).isEmpty();
        if (exists == liked) return;
        if (liked) {
            likeCommentsMapper.addLikeCommend(id, userId);
            commentsMapper.addLikeComm(id);
        } else {
            likeCommentsMapper.delLikeCommend(id, userId);
            commentsMapper.delLikeComm(id);
        }
    }

    public IPage<Comments> selectCommPage(
            int pageSize, int pageNum, String commentDetails, Integer playlistId) {
        QueryWrapper<Comments> query = new QueryWrapper<>();
        if (commentDetails != null && !commentDetails.isBlank())
            query.like("comm_details", commentDetails);
        if (playlistId != null) query.eq("comm_type", 1).eq("comm_targetid", playlistId);
        return commentsMapper.selectPage(
                Pagination.of(pageNum, pageSize), query.orderByDesc("comm_time", "comm_id"));
    }

    public void updateComment(Comments comm) {
        comm.setCommTime(null);
        Assert.isTrue(commentsMapper.updateById(comm) == 1, "记录不存在");
    }

    @Transactional
    public void deleteComm(Integer id) {
        Assert.isTrue(id != null && id > 0 && commentsMapper.deleteById(id) == 1, "记录不存在");
        likeCommentsMapper.delete(new QueryWrapper<LikeComments>().eq("likecomm_commid", id));
    }

    public List<LikeComments> likes(int commId, int userId) {
        return likeCommentsMapper.findUserLikes(commId, userId);
    }
}
