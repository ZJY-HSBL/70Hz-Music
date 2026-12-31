package com.example.musicserver.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.musicserver.pojo.Slide;

import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SlideMapper extends BaseMapper<Slide> {

    List<Slide> showSlide();

    void addSlide(Slide slide);

    void putSlide(Slide slide);

    void delSlide(int slideId);
}
