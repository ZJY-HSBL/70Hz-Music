package com.example.musicserver.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.musicserver.pojo.Comments;
import com.example.musicserver.pojo.LikeComments;
import com.example.musicserver.service.CommentsService;
import com.example.musicserver.utils.AdminResponse;
import com.example.musicserver.utils.Result;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/comments")
public class CommentsController {

    private final CommentsService commentsService;

    private final SessionAccess access;

    @GetMapping("/allComments")
    public Result<List<Comments>> allComments(
            @RequestParam int commTargetId,
            @RequestParam int commType,
            @SessionAttribute(name = SessionAccess.USER_ID, required = false) Integer viewerId) {
        return Result.success(commentsService.queryComments(commTargetId, commType, viewerId));
    }

    @PutMapping("/{id}/like")
    public Result<Void> setLike(
            @PathVariable int id,
            @RequestParam boolean liked,
            @SessionAttribute(name = SessionAccess.USER_ID, required = false) Integer userId) {
        if (userId == null) return Result.error("105", "请先登录");
        commentsService.setLike(id, userId, liked);
        return Result.success();
    }

    @PostMapping("/addComm")
    public Result<Void> addComm(
            @RequestBody Comments comment,
            @SessionAttribute(name = SessionAccess.USER_ID, required = false) Integer userId) {
        if (userId == null) return Result.error("105", "请先登录");
        comment.setCommUserId(userId);
        commentsService.addComm(comment);
        return Result.success();
    }

    @DeleteMapping("/delComm")
    public Result<Void> delComm(
            @RequestParam int commId,
            @SessionAttribute(name = SessionAccess.USER_ID, required = false) Integer userId) {
        if (userId == null) return Result.error("105", "请先登录");
        commentsService.deleteOwnComment(commId, userId);
        return Result.success();
    }

    @GetMapping("/addLikeComm")
    public AdminResponse<Void> addLikeComm(@RequestParam("commId") Integer commId) {
        commentsService.setLike(commId, access.requireUser(), true);
        return new AdminResponse<>("200", "点赞量+1", null, null);
    }

    @GetMapping("/delLikeComm")
    public AdminResponse<Void> delLikeComm(@RequestParam("commId") Integer commId) {
        commentsService.setLike(commId, access.requireUser(), false);
        return new AdminResponse<>("200", "点赞量-1", null, null);
    }

    @PostMapping("/addLikeCommend")
    public Result<?> addLikeCommend(
            @RequestParam("commId") Integer commId, @RequestParam("userId") Integer userId) {
        access.requireOwner(userId);
        commentsService.setLike(commId, userId, true);
        return Result.success();
    }

    @DeleteMapping("/delLikeCommend")
    public Result<?> delLikeCommend(
            @RequestParam("commId") Integer commId, @RequestParam("userId") Integer userId) {
        access.requireOwner(userId);
        commentsService.setLike(commId, userId, false);
        return Result.success();
    }

    @GetMapping("/likeCommById")
    public AdminResponse<List<LikeComments>> likeCommById(
            @RequestParam("commId") int commId, @RequestParam("userId") int userId) {
        access.requireOwner(userId);
        return new AdminResponse<>("200", "查询成功", commentsService.likes(commId, userId), null);
    }

    @GetMapping("/allCommPage")
    public AdminResponse<IPage<Comments>> selectCommPage(
            int pageSize,
            int pageNum,
            String commentDetails,
            @RequestParam(required = false) Integer playlistId) {
        access.requireAdmin();
        return AdminResponse.page(
                commentsService.selectCommPage(pageSize, pageNum, commentDetails, playlistId));
    }

    @PostMapping("/updateComm")
    public AdminResponse<Void> updateCommInfo(@RequestBody Comments comm) {
        access.requireAdmin();
        commentsService.updateComment(comm);
        return AdminResponse.success("修改成功");
    }

    @GetMapping("/deleteAComm")
    public AdminResponse<Void> deleteAComm(int id) {
        access.requireAdmin();
        commentsService.deleteComm(id);
        return AdminResponse.success("删除成功");
    }
}
