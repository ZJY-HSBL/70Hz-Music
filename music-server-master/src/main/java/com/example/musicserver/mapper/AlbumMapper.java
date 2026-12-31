package com.example.musicserver.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.musicserver.pojo.Album;

import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AlbumMapper extends BaseMapper<Album> {

    List<Album> queryAlbum(@Param("startIndex") int startIndex, @Param("pageSize") int pageSize);

    Album queryAlbumById(@Param("albumId") int albumId);

    List<Album> queryAlbumByName(String albumName);

    List<Album> albumOfSinger(@Param("singerId") int singerId);

    int countOfAlbum();

    void addAlbum(Album album);

    void putAlbum(Album album);

    void delAlbum(@Param("albumId") int albumId);

    List<Album> albumRecommend();
}
