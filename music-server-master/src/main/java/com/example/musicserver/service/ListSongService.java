package com.example.musicserver.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.musicserver.mapper.ListSongMapper;
import com.example.musicserver.mapper.ListsMapper;
import com.example.musicserver.mapper.SongMapper;
import com.example.musicserver.mapper.UserMapper;
import com.example.musicserver.pojo.ListSong;
import com.example.musicserver.pojo.Lists;
import com.example.musicserver.pojo.Song;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

import java.util.List;
import java.util.Map;

/** 歌单内歌曲的统一写入口。收藏歌单同时为协同过滤提供用户偏好。 */
@Service
@RequiredArgsConstructor
public class ListSongService {
    private final ListSongMapper tracks;
    private final ListsMapper playlists;
    private final SongMapper songs;
    private final UserMapper users;

    public List<Map<String, Object>> getListSong(Integer playlistId) {
        return tracks.getListSong(playlistId);
    }

    @Transactional
    public List<Song> setFavorite(int userId, int songId, boolean liked) {
        // 老账号可能没有收藏歌单。锁住用户，避免并发首次收藏创建多个歌单。
        Assert.notNull(users.lockUser(userId), "用户不存在");
        Integer playlistId = playlists.lockFavoriteId(userId);
        if (playlistId == null && liked) {
            Lists favorites = Lists.favoritesFor(userId);
            playlists.addLists(favorites);
            playlistId = favorites.getListId();
            tracks.copyFavorites(userId, playlistId);
        }
        if (playlistId != null) setMembership(playlistId, songId, liked);
        else songs.delSongOfUser(userId, songId);
        return songs.querySongOfUser(userId);
    }

    @Transactional
    public void setMembership(Integer playlistId, Integer songId, boolean present) {
        Assert.notNull(playlistId, "缺少歌单 ID");
        Assert.notNull(songId, "缺少歌曲 ID");
        Lists playlist = playlists.lockPlaylist(playlistId);
        Assert.notNull(playlist, "歌单不存在");
        QueryWrapper<ListSong> entry =
                new QueryWrapper<ListSong>()
                        .eq("songlist_listid", playlistId)
                        .eq("songlist_songid", songId);

        if (present) {
            Assert.notNull(songs.selectById(songId), "歌曲不存在");
            if (tracks.selectCount(entry) == 0) {
                ListSong track = new ListSong();
                track.setSongListId(playlistId);
                track.setSongId(songId);
                tracks.insert(track);
            }
        } else {
            tracks.delete(entry);
        }

        if (playlist.isFavorites()) {
            int userId = playlist.getListUserId();
            if (present) songs.addSongOfUser(userId, songId);
            else songs.delSongOfUser(userId, songId);
        }
    }
}
