package com.example.musicserver.recommendation;

import com.example.musicserver.mapper.ListsMapper;
import com.example.musicserver.mapper.PreferenceMapper;
import com.example.musicserver.mapper.SongMapper;
import com.example.musicserver.mapper.UserMapper;
import com.example.musicserver.pojo.Lists;
import com.example.musicserver.pojo.Song;
import com.example.musicserver.pojo.User;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RecommendationService {
    private final PreferenceMapper preferences;
    private final SongMapper songs;
    private final ListsMapper playlists;
    private final UserMapper users;
    private final RecommendationEngine engine = new RecommendationEngine();

    public record Recommendations<T>(List<T> items, double similarity) {}

    public Recommendations<Song> songsFor(int userId) {
        var match = engine.nearest(userId, preferences.songFavorites(userId));
        List<Song> candidates =
                match.itemIds().isEmpty() ? List.of() : songs.findSongsByIds(match.itemIds());
        if (candidates.size() == RecommendationEngine.LIMIT)
            return new Recommendations<>(candidates, match.similarity());
        List<Song> byStyle = styleOf(userId).map(songs::querySongOfUserStyle).orElseGet(List::of);
        return new Recommendations<>(
                engine.combine(Song::getSongId, candidates, byStyle, songs.getRankSongByCount()),
                match.similarity());
    }

    public Recommendations<Lists> playlistsFor(int userId) {
        var match = engine.nearest(userId, preferences.playlistFavorites(userId));
        List<Lists> candidates =
                match.itemIds().isEmpty() ? List.of() : playlists.selectBatchIds(match.itemIds());
        if (candidates.size() == RecommendationEngine.LIMIT)
            return new Recommendations<>(candidates, match.similarity());
        List<Lists> byStyle =
                styleOf(userId).map(playlists::queryListsByUserStyle).orElseGet(List::of);
        return new Recommendations<>(
                engine.combine(Lists::getListId, candidates, byStyle, playlists.randomList()),
                match.similarity());
    }

    public List<Lists> playlistsByStyle(String style) {
        List<Lists> byStyle = style.isBlank() ? List.of() : playlists.queryListsByUserStyle(style);
        return engine.combine(
                Lists::getListId, byStyle, playlists.topLists(), playlists.randomList());
    }

    private Optional<String> styleOf(int userId) {
        return Optional.ofNullable(users.userById(userId))
                .map(User::getUserStyle)
                .filter(s -> !s.isBlank());
    }
}
