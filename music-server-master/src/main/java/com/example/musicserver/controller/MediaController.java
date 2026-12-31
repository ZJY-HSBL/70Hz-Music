package com.example.musicserver.controller;

import com.example.musicserver.service.MediaService;
import com.example.musicserver.service.MediaService.Target;
import com.example.musicserver.utils.Result;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@RestController
@RequiredArgsConstructor
public class MediaController {
    private final MediaService media;

    private final SessionAccess access;

    @PostMapping("/file/upload")
    public Result<String> upload(@RequestParam MultipartFile file, @RequestParam String type)
            throws IOException {
        access.requireLogin();
        return Result.success(media.upload(type, file));
    }

    @PostMapping("/song/updateSong")
    public Map<String, String> updateSong(@RequestParam MultipartFile file, @RequestParam int id)
            throws IOException {
        access.requireAdmin();
        return Map.of(
                "code", "1", "message", "上传成功", "url", media.replace(Target.SONG_AUDIO, id, file));
    }

    @PostMapping("/song/updateSongPic")
    public Map<String, String> updateSongPic(@RequestParam MultipartFile file, @RequestParam int id)
            throws IOException {
        access.requireAdmin();
        return Map.of(
                "code", "1", "message", "上传成功", "pic", media.replace(Target.SONG_COVER, id, file));
    }

    @PostMapping("/lists/updateSongListPic")
    public Map<String, String> updateSongListPic(
            @RequestParam MultipartFile file, @RequestParam int id) throws IOException {
        access.requireAdmin();
        return Map.of(
                "code",
                "1",
                "message",
                "上传成功",
                "pic",
                media.replace(Target.PLAYLIST_COVER, id, file));
    }

    @PostMapping("/album/updateAlbumPic")
    public Map<String, String> updateAlbumPic(
            @RequestParam MultipartFile file, @RequestParam int id) throws IOException {
        access.requireAdmin();
        return Map.of(
                "code", "1", "message", "上传成功", "pic", media.replace(Target.ALBUM_COVER, id, file));
    }

    @PostMapping("/slide/updateSlidePic")
    public Map<String, String> updateSlidePic(
            @RequestParam MultipartFile file, @RequestParam int id) throws IOException {
        access.requireAdmin();
        return Map.of("code", "1", "message", "上传成功", "pic", media.replace(Target.SLIDE, id, file));
    }

    @PostMapping("/singer/updateSingerPic")
    public Map<String, String> updateSingerPic(
            @RequestParam MultipartFile file, @RequestParam int id) throws IOException {
        access.requireAdmin();
        return Map.of(
                "code",
                "1",
                "message",
                "上传成功",
                "pic",
                media.replace(Target.SINGER_PHOTO, id, file));
    }

    @PostMapping("/user/updateUserAvatar")
    public Map<String, String> updateUserAvatar(
            @RequestParam MultipartFile file, @RequestParam int id) throws IOException {
        access.requireAdmin();
        return Map.of(
                "code", "1", "message", "上传成功", "avatar", media.replace(Target.AVATAR, id, file));
    }
}
