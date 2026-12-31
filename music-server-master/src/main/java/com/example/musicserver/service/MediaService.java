package com.example.musicserver.service;

import com.example.musicserver.mapper.MediaMapper;
import com.example.musicserver.media.MediaStorage;
import com.example.musicserver.media.MediaStorage.Kind;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Service
@RequiredArgsConstructor
public class MediaService {
    private final MediaStorage storage;
    private final MediaMapper mapper;

    public enum Target {
        SONG_AUDIO,
        SONG_COVER,
        PLAYLIST_COVER,
        ALBUM_COVER,
        SINGER_PHOTO,
        SLIDE,
        AVATAR
    }

    public String upload(String type, MultipartFile file) throws IOException {
        return storage.save(Kind.parse(type), file);
    }

    @Transactional(rollbackFor = IOException.class)
    public String replace(Target target, int id, MultipartFile file) throws IOException {
        if (id <= 0) throw new IllegalArgumentException("记录 ID 无效");
        String path = storage.save(target == Target.SONG_AUDIO ? Kind.MUSIC : Kind.IMAGE, file);
        int affected =
                switch (target) {
                    case SONG_AUDIO -> mapper.songAudio(id, path);
                    case SONG_COVER -> mapper.songCover(id, path);
                    case PLAYLIST_COVER -> mapper.playlistCover(id, path);
                    case ALBUM_COVER -> mapper.albumCover(id, path);
                    case SINGER_PHOTO -> mapper.singerPhoto(id, path);
                    case SLIDE -> mapper.slideImage(id, path);
                    case AVATAR -> mapper.avatar(id, path);
                };
        if (affected != 1) throw new IllegalArgumentException("目标记录不存在");
        return path;
    }
}
