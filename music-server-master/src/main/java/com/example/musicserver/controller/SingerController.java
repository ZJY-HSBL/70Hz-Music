package com.example.musicserver.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.musicserver.pojo.Singer;
import com.example.musicserver.service.SingerService;
import com.example.musicserver.utils.AdminResponse;
import com.example.musicserver.utils.Pagination;
import com.example.musicserver.utils.Result;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/singer")
public class SingerController {

    private final SingerService singerService;

    private final SessionAccess access;

    @GetMapping("/allSinger")
    public Result<?> querySingers(
            @RequestParam("pageNum") int pageNum, @RequestParam("pageSize") int pageSize) {
        List<Singer> singerList =
                singerService.queryAllSinger(Pagination.offset(pageNum, pageSize), pageSize);
        int count = singerService.countOfSinger();

        return Result.page(singerList, count);
    }

    @GetMapping("/topSinger")
    public Result<?> topSinger() {
        List<Singer> singerList = singerService.topSinger();
        return Result.success(singerList);
    }

    @GetMapping("/singerByType")
    public Result<?> singerByType(
            @RequestParam("pageNum") int pageNum,
            @RequestParam("pageSize") int pageSize,
            @RequestParam("singerType") String singerType) {
        List<Singer> singerList =
                singerService.querySingerByType(
                        Pagination.offset(pageNum, pageSize), pageSize, singerType);
        int count = singerService.countOfSingerByType(singerType);

        return Result.page(singerList, count);
    }

    @GetMapping("/singerById")
    public Result<?> singerById(@RequestParam("singerId") int singerId) {
        Singer singer = singerService.querySingerById(singerId);
        return Result.success(singer);
    }

    @GetMapping("/singerByName")
    public Result<?> singerByName(@RequestParam("singerName") String singerName) {
        List<Singer> list = singerService.querySingerByName(singerName);
        return Result.success(list);
    }

    @GetMapping("/getSingerByPicName")
    public AdminResponse<List<Singer>> getSingerByPicName(String picName) {
        return AdminResponse.data(singerService.getSingerByPicName(picName));
    }

    @GetMapping("/allSingerPage")
    public AdminResponse<IPage<Singer>> selectAllSingerPage(
            int pageSize, int pageNum, String singerName) {
        access.requireAdmin();
        return AdminResponse.page(singerService.selectAllSingerPage(pageSize, pageNum, singerName));
    }

    @GetMapping("/allSingers")
    public AdminResponse<List<Singer>> selectAllSinger() {
        return AdminResponse.list(singerService.selectAllSinger());
    }

    @PostMapping("/add")
    public AdminResponse<Void> addSinger(@RequestBody Singer singer) {
        access.requireAdmin();
        singerService.addSinger(singer);
        return AdminResponse.success("添加成功");
    }

    @PostMapping("/updateSingerInfo")
    public AdminResponse<Void> updateSingerInfo(@RequestBody Singer singer) {
        access.requireAdmin();
        singerService.updateSinger(singer);
        return AdminResponse.success("修改成功");
    }

    @GetMapping("/deleteASinger")
    public AdminResponse<Void> deleteASinger(int id) {
        access.requireAdmin();
        singerService.deleteSinger(id);
        return AdminResponse.success("删除成功");
    }
}
