package com.example.musicserver.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.musicserver.pojo.ListSong;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
public interface ListSongMapper extends BaseMapper<ListSong> {

    List<Map<String, Object>> getListSong(@Param("songListId") Integer songListId);

    @Insert(
            "INSERT INTO songlist(songlist_listid,songlist_songid) SELECT DISTINCT"
                + " #{playlistId},u.usersong_songid FROM usersong u JOIN song s ON"
                + " s.song_id=u.usersong_songid WHERE u.usersong_userid=#{userId}")
    void copyFavorites(@Param("userId") int userId, @Param("playlistId") int playlistId);
}
