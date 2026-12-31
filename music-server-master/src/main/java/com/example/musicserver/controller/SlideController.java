package com.example.musicserver.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.musicserver.pojo.Slide;
import com.example.musicserver.service.SlideService;
import com.example.musicserver.utils.AdminResponse;
import com.example.musicserver.utils.Result;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/slide")
public class SlideController {

    private final SlideService slideService;

    private final SessionAccess access;

    @GetMapping("/showSlide")
    public Result<?> showSlide() {
        List<Slide> slides = slideService.showSlide();
        return Result.success(slides);
    }

    @PostMapping("/addSlide")
    public Result<?> addSlide(@RequestBody Slide slide) {
        access.requireAdmin();
        slideService.addSlide(slide);
        return Result.success();
    }

    @PutMapping("/putSlide")
    public Result<?> putSlide(@RequestBody Slide slide) {
        access.requireAdmin();
        slideService.putSlide(slide);
        return Result.success();
    }

    @DeleteMapping("/delSlide/{id}")
    public Result<?> delSlide(@PathVariable int id) {
        access.requireAdmin();
        slideService.delSlide(id);
        return Result.success();
    }

    @PostMapping("/addSlides")
    public AdminResponse<Void> addSlides(@RequestBody Slide slide) {
        access.requireAdmin();
        slideService.addSlides(slide);
        return AdminResponse.success("添加成功");
    }

    @GetMapping("/getAllSlidePage")
    public AdminResponse<IPage<Slide>> getAllSlidePage(int pageSize, int pageNum, String name) {
        access.requireAdmin();
        return AdminResponse.page(slideService.getAllSlidePage(pageSize, pageNum, name));
    }

    @GetMapping("/deleteASlide")
    public AdminResponse<Void> deleteASlide(int id) {
        access.requireAdmin();
        slideService.deleteSlide(id);
        return AdminResponse.success("删除成功");
    }

    @PostMapping("/updateSlide")
    public AdminResponse<Void> updateSlideInfo(@RequestBody Slide slide) {
        access.requireAdmin();
        slideService.updateSlide(slide);
        return AdminResponse.success("修改成功");
    }
}
