package com.example.musicserver.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.example.musicserver.mapper.*;
import com.example.musicserver.pojo.*;

import org.junit.jupiter.api.Test;

class ListSongServiceTest {
    private final ListSongMapper tracks = mock(ListSongMapper.class);
    private final ListsMapper playlists = mock(ListsMapper.class);
    private final SongMapper songs = mock(SongMapper.class);
    private final UserMapper users = mock(UserMapper.class);
    private final ListSongService service = new ListSongService(tracks, playlists, songs, users);

    @Test
    void repairsMissingPlaylistOnlyWhenNeeded() {
        when(users.lockUser(1)).thenReturn(1);
        when(playlists.lockFavoriteId(1)).thenReturn(null);
        when(playlists.addLists(any()))
                .thenAnswer(
                        call -> {
                            Lists created = call.getArgument(0);
                            assertEquals(1, created.getListUserId());
                            assertTrue(created.isFavorites());
                            created.setListId(9);
                            return 1;
                        });
        when(playlists.lockPlaylist(9)).thenReturn(Lists.favoritesFor(1));
        when(songs.selectById(5)).thenReturn(new Song());
        service.setFavorite(1, 5, true);
        verify(tracks).copyFavorites(1, 9);
        verify(songs).addSongOfUser(1, 5);
    }

    @Test
    void ordinaryPlaylistDoesNotChangeUserPreferencesOrDuplicateTracks() {
        when(playlists.lockPlaylist(4)).thenReturn(new Lists());
        when(songs.selectById(5)).thenReturn(new Song());
        when(tracks.selectCount(any())).thenReturn(1L);
        service.setMembership(4, 5, true);
        verify(tracks, never()).insert(any(ListSong.class));
        verify(songs, never()).addSongOfUser(anyInt(), anyInt());
    }

    @Test
    void removalFromFavoritePlaylistAlsoRemovesPreference() {
        when(playlists.lockPlaylist(6)).thenReturn(Lists.favoritesFor(1));
        service.setMembership(6, 12, false);
        verify(tracks).delete(any());
        verify(songs).delSongOfUser(1, 12);
    }
}
