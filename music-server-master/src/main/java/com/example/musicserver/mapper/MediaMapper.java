package com.example.musicserver.mapper;

import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

public interface MediaMapper {
    @Update("UPDATE song SET song_pic=#{path}, update_time=NOW() WHERE song_id=#{id}")
    int songCover(@Param("id") int id, @Param("path") String path);

    @Update("UPDATE song SET song_filepath=#{path}, update_time=NOW() WHERE song_id=#{id}")
    int songAudio(@Param("id") int id, @Param("path") String path);

    @Update("UPDATE album SET album_img=#{path}, update_time=NOW() WHERE album_id=#{id}")
    int albumCover(@Param("id") int id, @Param("path") String path);

    @Update("UPDATE singer SET singer_photo=#{path} WHERE singer_id=#{id}")
    int singerPhoto(@Param("id") int id, @Param("path") String path);

    @Update("UPDATE lists SET list_img=#{path}, update_time=NOW() WHERE list_id=#{id}")
    int playlistCover(@Param("id") int id, @Param("path") String path);

    @Update("UPDATE slide SET slide_img=#{path}, update_time=NOW() WHERE slide_id=#{id}")
    int slideImage(@Param("id") int id, @Param("path") String path);

    @Update("UPDATE user SET user_photo=#{path}, update_time=NOW() WHERE user_id=#{id}")
    int avatar(@Param("id") int id, @Param("path") String path);
}
