package com.example.musicserver.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.musicserver.mapper.SlideMapper;
import com.example.musicserver.pojo.Slide;
import com.example.musicserver.utils.Pagination;
import com.example.musicserver.utils.TimeFormats;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.util.Assert;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SlideService {

    private final SlideMapper slideMapper;

    public List<Slide> showSlide() {
        return slideMapper.showSlide();
    }

    public void addSlide(Slide slide) {
        slideMapper.addSlide(slide);
    }

    public void putSlide(Slide slide) {
        slideMapper.putSlide(slide);
    }

    public void delSlide(int slideId) {
        slideMapper.delSlide(slideId);
    }

    public void addSlides(Slide slide) {
        slide.setCreateTime(TimeFormats.now());
        slideMapper.insert(slide);
    }

    public IPage<Slide> getAllSlidePage(int pageSize, int pageNum, String name) {
        QueryWrapper<Slide> queryWrapper = new QueryWrapper<>();
        if (name != null && !"".equals(name)) {
            queryWrapper.like("slide_name", name);
        }
        return slideMapper.selectPage(Pagination.of(pageNum, pageSize), queryWrapper);
    }

    public Slide selectSlideById(Integer id) {
        return slideMapper.selectById(id);
    }

    public void deleteSlide(Integer id) {
        Assert.isTrue(id != null && id > 0 && slideMapper.deleteById(id) == 1, "记录不存在");
    }

    public void updateSlide(Slide slide) {
        slide.setUpdateTime(TimeFormats.now());
        Assert.isTrue(slideMapper.updateById(slide) == 1, "记录不存在");
    }
}
