package com.example.musicserver.controller;

import com.example.musicserver.pojo.Lists;
import com.example.musicserver.pojo.Song;
import com.example.musicserver.recommendation.RecommendationService;
import com.example.musicserver.recommendation.RecommendationService.Recommendations;
import com.example.musicserver.utils.Result;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Locale;

@RestController
@RequestMapping("/lists")
@RequiredArgsConstructor
public class RecommendationController {
    private final RecommendationService recommendations;

    public record Response<T>(String code, String message, List<T> data, String similar) {
        static <T> Response<T> from(Recommendations<T> recommendations) {
            String percent =
                    String.format(Locale.ROOT, "相似度：%.2f%%", recommendations.similarity() * 100);
            return new Response<>("1", "推荐成功", recommendations.items(), percent);
        }
    }

    @GetMapping("/getRecommendSong")
    public Response<Song> songs(@RequestParam int userId) {
        return Response.from(recommendations.songsFor(userId));
    }

    @GetMapping("/getRecommendList")
    public Response<Lists> playlists(@RequestParam int userId) {
        return Response.from(recommendations.playlistsFor(userId));
    }

    @GetMapping("/listByUserStyle")
    public Result<List<Lists>> byStyle(@RequestParam String userStyle) {
        return Result.success(recommendations.playlistsByStyle(userStyle));
    }
}
