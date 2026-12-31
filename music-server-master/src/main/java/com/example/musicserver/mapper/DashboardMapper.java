package com.example.musicserver.mapper;

import org.apache.ibatis.annotations.Select;

import java.util.List;

/** 只读取统计所需的分组和计数，避免传输用户资料、歌词和图片路径。 */
public interface DashboardMapper {
    record Group(String category, long total) {}

    @Select("SELECT CAST(user_gender AS CHAR), COUNT(*) FROM user GROUP BY user_gender")
    List<Group> userGenders();

    @Select("SELECT user_style, COUNT(*) FROM user GROUP BY user_style")
    List<Group> userStyles();

    @Select("SELECT CAST(sex AS CHAR), COUNT(*) FROM singer GROUP BY sex")
    List<Group> singerGenders();

    @Select("SELECT location, COUNT(*) FROM singer GROUP BY location")
    List<Group> singerCountries();

    @Select("SELECT style, COUNT(*) FROM song GROUP BY style")
    List<Group> songStyles();

    @Select("SELECT list_type, COUNT(*) FROM lists GROUP BY list_type")
    List<Group> playlistStyles();

    @Select("SELECT COUNT(*) FROM album")
    long albumCount();
}
