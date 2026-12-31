package com.example.musicserver.controller;

import com.example.musicserver.pojo.ListSong;
import com.example.musicserver.service.ListSongService;
import com.example.musicserver.utils.AdminResponse;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/listSong")
public class ListSongController {

    private final ListSongService listSongService;

    private final SessionAccess access;

    @GetMapping("/getListSong")
    public AdminResponse<List<Map<String, Object>>> getListSong(Integer songListId) {
        var rows = listSongService.getListSong(songListId);
        return rows.isEmpty()
                ? new AdminResponse<>("0", "查询结果为空", rows, null)
                : AdminResponse.data(rows);
    }

    @PostMapping("/addSongToSongList")
    public AdminResponse<Void> addSongToSongList(@RequestBody ListSong listSong) {
        access.requireAdmin();
        listSongService.setMembership(listSong.getSongListId(), listSong.getSongId(), true);
        return AdminResponse.success("添加成功");
    }

    @GetMapping("/deleteASongFromSongList")
    public AdminResponse<Void> deleteASongFromSongList(Integer songListId, Integer songId) {
        access.requireAdmin();
        listSongService.setMembership(songListId, songId, false);
        return AdminResponse.success("删除成功");
    }
}
