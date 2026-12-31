package com.example.musicserver.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.musicserver.mapper.ListSongMapper;
import com.example.musicserver.mapper.SongMapper;
import com.example.musicserver.pojo.ListSong;
import com.example.musicserver.pojo.Song;
import com.example.musicserver.utils.Pagination;
import com.example.musicserver.utils.TimeFormats;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

import java.util.*;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SongService {

    private final ListSongMapper listSongMapper;

    private final SongMapper songMapper;

    public Song querySongById(int listId) {
        return songMapper.querySongById(listId);
    }

    public List<Song> queryAllSong(int startIndex, int pageSize) {
        return songMapper.queryAllSong(startIndex, pageSize);
    }

    public int countOfSongs() {
        return songMapper.countOfSongs();
    }

    public List<Song> querySongByName(String songName) {
        return songMapper.querySongByName(songName);
    }

    public List<Song> querySongOfList(int listId) {
        return songMapper.querySongOfList(listId);
    }

    public List<Song> querySongOfSinger(int singerId) {
        return songMapper.querySongOfSinger(singerId);
    }

    public List<Song> querySongOfUser(int userId) {
        return songMapper.querySongOfUser(userId);
    }

    public List<Song> querySongOfAlbum(int albumId) {
        return songMapper.querySongOfAlbum(albumId);
    }

    public void addSong(Song song) {
        songMapper.addSong(song);
    }

    public void putSong(Song song) {
        songMapper.putSong(song);
    }

    public void addSongs(Song song) {
        Assert.hasText(song.getSongName(), "歌曲名不能为空");
        song.setCreateTime(TimeFormats.now());
        song.setPlayCount(0);
        songMapper.insert(song);
    }

    public IPage<Song> selectSingerSongPage(
            int pageSize, int pageNum, String songName, int singerId) {
        QueryWrapper<Song> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("song_singer", singerId);
        if (songName != null && !"".equals(songName)) {
            queryWrapper.like("song_name", songName);
        }
        return songMapper.selectPage(Pagination.of(pageNum, pageSize), queryWrapper);
    }

    public List<Song> selectAllSongBySingerId(Integer singerId) {
        return songMapper.selectList(new QueryWrapper<Song>().eq("song_singer", singerId));
    }

    public void updateSong(Song song) {
        song.setUpdateTime(TimeFormats.now());
        Assert.isTrue(songMapper.updateById(song) == 1, "记录不存在");
    }

    @Transactional
    public void deleteSong(Integer id) {
        Assert.isTrue(id != null && id > 0, "歌曲 ID 无效");
        listSongMapper.delete(new QueryWrapper<ListSong>().eq("songlist_songid", id));
        songMapper.removeFavorites(id);
        Assert.isTrue(songMapper.deleteById(id) == 1, "歌曲不存在");
    }

    @Transactional
    public void deleteSongsBySinger(int singerId) {
        for (Song song :
                songMapper.selectList(new QueryWrapper<Song>().eq("song_singer", singerId))) {
            deleteSong(song.getSongId());
        }
    }

    public Song selectSongById(Integer id) {
        return songMapper.selectById(id);
    }

    public List<Song> selectAllSong() {
        return songMapper.selectList(null);
    }

    public List<Song> getAllSongByKeywords(String keywords) {
        return songMapper.getAllSongByKeywords(keywords);
    }

    public List<Song> selectAllSongBySingerIdAlias(Integer singerId) {
        return songMapper.selectAllSongBySingerIdAlias(singerId);
    }

    public List<Song> getASongBySongIdAlias(Integer songId) {
        return songMapper.getASongBySongIdAlias(songId);
    }

    public List<Song> getRankSong() {
        return songMapper.getRankSongByCount();
    }

    public List<Song> getRandomSong() {
        return songMapper.getRandomSongByCount();
    }

    public void increasePlayCount(Integer songId) {
        songMapper.increasePlayCount(songId);
    }
}
