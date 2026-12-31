package com.example.musicserver.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.musicserver.pojo.Singer;

import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SingerMapper extends BaseMapper<Singer> {

    List<Singer> queryAllSinger(
            @Param("startIndex") int startIndex, @Param("pageSize") int pageSize);

    List<Singer> topSinger();

    List<Singer> querySingerByType(
            @Param("startIndex") int startIndex,
            @Param("pageSize") int pageSize,
            @Param("singerType") String singerType);

    Singer querySingerById(int singerId);

    int countOfSinger();

    int countOfSingerByType(@Param("singerType") String singerType);

    int addSinger(Singer singer);

    int updateSinger(Singer singer);

    int deleteSinger(Integer id);

    List<Singer> querySingerByName(String singerName);

    List<Singer> getSingerByPicName(String picName);
}
