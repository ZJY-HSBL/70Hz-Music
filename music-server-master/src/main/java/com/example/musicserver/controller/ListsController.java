package com.example.musicserver.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.musicserver.pojo.*;
import com.example.musicserver.pojo.Lists;
import com.example.musicserver.service.*;
import com.example.musicserver.utils.AdminResponse;
import com.example.musicserver.utils.Pagination;
import com.example.musicserver.utils.Result;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/lists")
public class ListsController {

    private final ListsService listsService;
    private final ListSongService tracks;

    private final SessionAccess access;

    @GetMapping("/allLists")
    public Result<?> allLists(
            @RequestParam("pageNum") int pageNum, @RequestParam("pageSize") int pageSize) {
        List<Lists> list = listsService.queryLists(Pagination.offset(pageNum, pageSize), pageSize);
        int count = listsService.countOfList();

        return Result.page(list, count);
    }

    @GetMapping("/listByType")
    public Result<?> listByType(
            @RequestParam("pageNum") int pageNum,
            @RequestParam("pageSize") int pageSize,
            @RequestParam("listType") String listType) {
        List<Lists> list =
                listsService.queryListsByType(
                        Pagination.offset(pageNum, pageSize), pageSize, listType);
        int count = listsService.countOfListByType(listType);

        return Result.page(list, count);
    }

    @GetMapping("/listByName")
    public Result<?> listByName(@RequestParam("listName") String listName) {
        List<Lists> list = listsService.queryListByName(listName);
        return Result.success(list);
    }

    @GetMapping("/topLists")
    public Result<?> topLists() {
        List<Lists> list = listsService.topLists();
        return Result.success(list);
    }

    @GetMapping("/userLikeSong")
    public Result<?> userLikeSong(@RequestParam("userId") int userId) {
        List<Lists> list = listsService.queryUserLikeSong(userId);
        return Result.success(list);
    }

    @GetMapping("/rankTopLists")
    public Result<?> rankTopLists() {
        List<Lists> list = listsService.rankTopLists();
        return Result.success(list);
    }

    @GetMapping("/rankYearLists")
    public Result<?> rankYearLists() {
        List<Lists> list = listsService.rankYearLists();
        return Result.success(list);
    }

    @GetMapping("/listByUserId")
    public Result<?> listByUserId(int userId) {
        List<Lists> list = listsService.queryListsByUserId(userId);
        return Result.success(list);
    }

    @GetMapping("/colListByUserId")
    public Result<?> colListByUserId(int userId) {
        List<Lists> list = listsService.colListsByUserId(userId);
        return Result.success(list);
    }

    @GetMapping("/isCol")
    public Result<?> isCol(@RequestParam("listId") int listId, @RequestParam("userId") int userId) {
        int isCol = listsService.isCol(listId, userId);
        return Result.success(isCol);
    }

    @PostMapping("/addCol")
    public Result<?> addCol(
            @RequestParam("listId") int listId, @RequestParam("userId") int userId) {
        access.requireOwner(userId);
        listsService.addCol(listId, userId);
        return Result.success();
    }

    @DeleteMapping("/delCol/{listId}/{userId}")
    public Result<?> delCol(
            @PathVariable("listId") int listId, @PathVariable("userId") int userId) {
        access.requireOwner(userId);
        listsService.delCol(listId, userId);
        return Result.success();
    }

    @GetMapping("/listById")
    public Result<?> listById(int listId) {
        Lists list = listsService.queryListById(listId);
        return Result.success(list);
    }

    @PostMapping("/addSongToList/{songId}/{listId}")
    public Result<?> addSongToList(
            @PathVariable("songId") int songId, @PathVariable("listId") int listId) {
        requirePlaylistOwner(listId);
        tracks.setMembership(listId, songId, true);
        return Result.success();
    }

    @PostMapping("/addLists")
    public Result<Void> addList(@RequestBody Lists lists) {
        lists.setListUserId(access.requireUser());
        listsService.addLists(lists);
        return Result.success();
    }

    @PutMapping("putLists")
    public Result<?> putLists(@RequestBody Lists lists) {
        requirePlaylistOwner(lists.getListId());
        listsService.putLists(lists);
        return Result.success();
    }

    @DeleteMapping("/delLists/{id}")
    public Result<?> delLists(@PathVariable int id) {
        requirePlaylistOwner(id);
        listsService.deleteSongList(id);
        return Result.success();
    }

    @PostMapping("/addSongList")
    public AdminResponse<Void> addSongList(@RequestBody Lists lists) {
        access.requireAdmin();
        listsService.addSongList(lists);
        return AdminResponse.success("添加成功");
    }

    @GetMapping("/getAllSongListPage")
    public AdminResponse<IPage<Lists>> getAllSongListPage(int pageSize, int pageNum, String title) {
        access.requireAdmin();
        return AdminResponse.page(
                listsService.page(pageNum, pageSize, title, ListsService.Category.PLAYLIST));
    }

    @GetMapping("/getAllRankListPage")
    public AdminResponse<IPage<Lists>> getAllRankListPage(int pageSize, int pageNum, String title) {
        access.requireAdmin();
        return AdminResponse.page(
                listsService.page(pageNum, pageSize, title, ListsService.Category.RANKING));
    }

    @GetMapping("/getAllSongList")
    public AdminResponse<List<Lists>> getAllSong() {
        return AdminResponse.list(listsService.selectAllSongList());
    }

    @GetMapping("/deleteASongList")
    public AdminResponse<Void> deleteASongList(int id) {
        access.requireAdmin();
        listsService.deleteSongList(id);
        return AdminResponse.success("删除成功");
    }

    @PostMapping("/updateSongList")
    public AdminResponse<Void> updateSongList(@RequestBody Lists lists) {
        access.requireAdmin();
        listsService.updateSongList(lists);
        return AdminResponse.success("修改成功");
    }

    @GetMapping("/getAllSongListByKeywords")
    public AdminResponse<List<Map<String, Object>>> getAllSongListByKeywords(String keywords) {
        return AdminResponse.list(listsService.getAllSongListByKeywords(keywords));
    }

    private void requirePlaylistOwner(Integer listId) {
        access.requireUser();
        Lists stored = listId == null ? null : listsService.selectSongListById(listId);
        if (stored == null) throw new IllegalArgumentException("歌单不存在");
        access.requireOwner(stored.getListUserId());
    }
}
