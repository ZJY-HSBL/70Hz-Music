package com.example.musicserver.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.musicserver.pojo.Album;
import com.example.musicserver.service.AlbumService;
import com.example.musicserver.utils.AdminResponse;
import com.example.musicserver.utils.Pagination;
import com.example.musicserver.utils.Result;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/album")
public class AlbumController {

    private final AlbumService albumService;

    private final SessionAccess access;

    @GetMapping("/queryAlbums")
    public Result<?> queryAllAlbum(
            @RequestParam("pageNum") int pageNum, @RequestParam("pageSize") int pageSize) {
        List<Album> albumList =
                albumService.queryAlbum(Pagination.offset(pageNum, pageSize), pageSize);
        int count = albumService.countOfAlbum();

        return Result.page(albumList, count);
    }

    @GetMapping("/albumById")
    public Result<?> albumById(@RequestParam("albumId") int albumId) {
        Album album = albumService.queryAlbumById(albumId);
        return Result.success(album);
    }

    @GetMapping("/albumByName")
    public Result<?> albumByName(@RequestParam("albumName") String albumName) {
        List<Album> list = albumService.queryAlbumByName(albumName);
        return Result.success(list);
    }

    @GetMapping("/albumOfSinger")
    public Result<?> albumOfSinger(@RequestParam("singerId") int singerId) {
        List<Album> albumList = albumService.albumOfSinger(singerId);
        return Result.success(albumList);
    }

    @GetMapping("/albumRecommend")
    public Result<?> albumRecommend() {
        List<Album> albumList = albumService.albumRecommend();
        return Result.success(albumList);
    }

    @PostMapping("/addAlbum")
    public Result<?> addAlbum(@RequestBody Album album) {
        access.requireAdmin();
        albumService.addAlbum(album);
        return Result.success();
    }

    @PutMapping("/putAlbum")
    public Result<?> putAlbum(@RequestBody Album album) {
        access.requireAdmin();
        albumService.putAlbum(album);
        return Result.success();
    }

    @DeleteMapping("/delAlbum/{id}")
    public Result<?> delAlbum(@PathVariable int id) {
        access.requireAdmin();
        albumService.delAlbum(id);
        return Result.success();
    }

    @GetMapping("/AlbumBySinger")
    public AdminResponse<List<Album>> selectAlbumBySinger(
            @RequestParam("albumSinger") int albumSinger) {
        return AdminResponse.data(albumService.selectAlbumBySinger(albumSinger));
    }

    @PostMapping("/addAlbums")
    public AdminResponse<Void> addAlbums(@RequestBody Album album) {
        access.requireAdmin();
        albumService.addAlbums(album);
        return AdminResponse.success("添加成功");
    }

    @GetMapping("/getAllAlbumsPage")
    public AdminResponse<IPage<Album>> getAllAlbumsPage(int pageSize, int pageNum, String name) {
        access.requireAdmin();
        return AdminResponse.page(albumService.getAllAlbumsPage(pageSize, pageNum, name));
    }

    @GetMapping("/getAllAlbum")
    public AdminResponse<List<Album>> getAllAlbum() {
        return AdminResponse.list(albumService.selectAllAlbum());
    }

    @GetMapping("/deleteAlbum")
    public AdminResponse<Void> deleteAlbum(int id) {
        access.requireAdmin();
        albumService.deleteAlbum(id);
        return AdminResponse.success("删除成功");
    }

    @PostMapping("/updateAlbum")
    public AdminResponse<Void> updateAlbumInfo(@RequestBody Album album) {
        access.requireAdmin();
        albumService.updateAlbum(album);
        return AdminResponse.success("修改成功");
    }
}
