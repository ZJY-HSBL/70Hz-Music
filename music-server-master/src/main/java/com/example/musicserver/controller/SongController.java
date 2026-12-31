package com.example.musicserver.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.musicserver.pojo.Song;
import com.example.musicserver.service.ListSongService;
import com.example.musicserver.service.SongService;
import com.example.musicserver.utils.AdminResponse;
import com.example.musicserver.utils.Pagination;
import com.example.musicserver.utils.Result;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/song")
public class SongController {

    private final SongService songService;
    private final ListSongService tracks;

    private final SessionAccess access;

    @GetMapping("/querySongs")
    public Result<?> querySongs(
            @RequestParam("pageNum") int pageNum, @RequestParam("pageSize") int pageSize) {
        List<Song> list = songService.queryAllSong(Pagination.offset(pageNum, pageSize), pageSize);
        int count = songService.countOfSongs();

        return Result.page(list, count);
    }

    @GetMapping("/songOfLists")
    public Result<?> songByList(int listId) {
        List<Song> songList = songService.querySongOfList(listId);
        return Result.success(songList);
    }

    @GetMapping("/songByName")
    public Result<?> songByName(@RequestParam("songName") String songName) {
        List<Song> list = songService.querySongByName(songName);
        return Result.success(list);
    }

    @GetMapping("/songOfAlbum")
    public Result<?> songOfAlbum(@RequestParam("albumId") int albumId) {
        List<Song> songList = songService.querySongOfAlbum(albumId);
        return Result.success(songList);
    }

    @GetMapping("/songOfSinger")
    public Result<?> songOfSinger(@RequestParam("singerId") int singerId) {
        List<Song> songList = songService.querySongOfSinger(singerId);
        return Result.success(songList);
    }

    @GetMapping("/songOfUser")
    public Result<?> songOfUser(@RequestParam("userId") int userId) {
        List<Song> song = songService.querySongOfUser(userId);
        return Result.success(song);
    }

    @PostMapping("/addSongOfUser")
    public Result<List<Song>> addCol(@RequestParam int userId, @RequestParam int songId) {
        access.requireOwner(userId);
        return Result.success(tracks.setFavorite(userId, songId, true));
    }

    @DeleteMapping("/delSongOfUser/{userId}/{songId}")
    public Result<List<Song>> delCol(@PathVariable int userId, @PathVariable int songId) {
        access.requireOwner(userId);
        return Result.success(tracks.setFavorite(userId, songId, false));
    }

    @PutMapping("/putSong")
    public Result<?> putSong(@RequestBody Song song) {
        access.requireAdmin();
        songService.putSong(song);
        return Result.success();
    }

    @DeleteMapping("/delSong/{id}")
    public Result<?> delSong(@PathVariable int id) {
        access.requireAdmin();
        songService.deleteSong(id);
        return Result.success();
    }

    @PostMapping("/add")
    public AdminResponse<Void> addSong(@RequestBody Song song) {
        access.requireAdmin();
        songService.addSongs(song);
        return AdminResponse.success("添加成功");
    }

    @GetMapping("/singerSongPage")
    public AdminResponse<IPage<Song>> selectSingerSongPage(
            int pageSize, int pageNum, String songName, int singerId) {
        access.requireAdmin();
        return AdminResponse.page(
                songService.selectSingerSongPage(pageSize, pageNum, songName, singerId));
    }

    @GetMapping("/allSong")
    public AdminResponse<List<Song>> selectAllSong(Integer singerId) {
        return AdminResponse.data(songService.selectAllSongBySingerId(singerId));
    }

    @GetMapping("/allSongAlias")
    public AdminResponse<List<Song>> selectAllSongAlias(Integer singerId) {
        return AdminResponse.data(songService.selectAllSongBySingerIdAlias(singerId));
    }

    @GetMapping("/getAllSong")
    public AdminResponse<List<Song>> getAllSong() {
        return AdminResponse.list(songService.selectAllSong());
    }

    @GetMapping("/getAllSongByKeywords")
    public AdminResponse<List<Song>> getAllSongByKeywords(String keywords) {
        return AdminResponse.list(songService.getAllSongByKeywords(keywords));
    }

    @GetMapping("/getASongBySongId")
    public Song getASongBySongId(Integer songId) {
        return songService.selectSongById(songId);
    }

    @PostMapping("/updateSongInfo")
    public AdminResponse<Void> updateSongInfo(@RequestBody Song song) {
        access.requireAdmin();
        songService.updateSong(song);
        return AdminResponse.success("修改成功");
    }

    @GetMapping("/getASongBySongIdAlias")
    public AdminResponse<List<Song>> getASongBySongIdAlias(Integer songId) {
        return AdminResponse.data(songService.getASongBySongIdAlias(songId));
    }

    @GetMapping("/deleteASong")
    public AdminResponse<Void> deleteASong(int id) {
        access.requireAdmin();
        songService.deleteSong(id);
        return AdminResponse.success("删除成功");
    }

    @GetMapping("/getRankSong")
    public AdminResponse<List<Song>> getRankSong() {
        return AdminResponse.data(songService.getRankSong());
    }

    @GetMapping("/getRandomSong")
    public AdminResponse<List<Song>> getRandomSong() {
        return AdminResponse.data(songService.getRandomSong());
    }

    @GetMapping("/increasePlayCount")
    public AdminResponse<Void> increasePlayCount(@RequestParam("songId") Integer songId) {
        songService.increasePlayCount(songId);
        return AdminResponse.success("播放量+1");
    }
}
