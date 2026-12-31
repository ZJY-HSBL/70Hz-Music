package com.example.musicserver.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.musicserver.pojo.Song;

import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SongMapper extends BaseMapper<Song> {

    List<Song> getAllSongByKeywords(@Param("keywords") String keywords);

    List<Song> selectAllSongBySingerIdAlias(@Param("singerId") Integer singerId);

    List<Song> getASongBySongIdAlias(@Param("id") Integer id);

    List<Song> getRankSongByCount();

    List<Song> getRandomSongByCount();

    void increasePlayCount(Integer songId);

    List<Song> queryAllSong(@Param("startIndex") int startIndex, @Param("pageSize") int pageSize);

    List<Song> querySongByName(String songName);

    List<Song> querySongOfList(int listId);

    List<Song> querySongOfAlbum(int albumId);

    List<Song> querySongOfSinger(int singerId);

    List<Song> querySongOfUser(int userId);

    void addSongOfUser(@Param("userId") int userId, @Param("songId") int songId);

    void delSongOfUser(@Param("userId") int userId, @Param("songId") int songId);

    int countOfSongs();

    Song querySongById(int songId);

    void addSong(Song song);

    void putSong(Song song);

    void delSong(int songId);

    List<Song> querySongOfUserStyle(String userStyle);

    List<Song> findSongsByIds(@Param("ids") List<Integer> ids);

    @org.apache.ibatis.annotations.Delete("DELETE FROM usersong WHERE usersong_songid = #{songId}")
    void removeFavorites(@Param("songId") int songId);
}
