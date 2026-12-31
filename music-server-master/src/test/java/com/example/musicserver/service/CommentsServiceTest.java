package com.example.musicserver.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.example.musicserver.mapper.*;
import com.example.musicserver.pojo.LikeComments;

import org.junit.jupiter.api.Test;

import java.util.List;

class CommentsServiceTest {
    private final CommentsMapper comments = mock(CommentsMapper.class);
    private final LikeCommentsMapper likes = mock(LikeCommentsMapper.class);
    private final CommentsService service = new CommentsService(likes, comments);

    @Test
    void repeatedLikeDoesNotRaiseTheCounterTwice() {
        when(comments.lockAuthor(1)).thenReturn(2);
        when(likes.findUserLikes(1, 3))
                .thenReturn(List.of())
                .thenReturn(List.of(new LikeComments()));
        service.setLike(1, 3, true);
        service.setLike(1, 3, true);
        verify(likes).addLikeCommend(1, 3);
        verify(comments).addLikeComm(1);
    }

    @Test
    void cannotDeleteAnotherPersonsComment() {
        when(comments.lockAuthor(1)).thenReturn(2);
        assertThrows(IllegalArgumentException.class, () -> service.deleteOwnComment(1, 3));
        verify(comments, never()).deleteById(1);
    }

    @Test
    void missingCommentDoesNotReportSuccessfulDeletion() {
        when(comments.deleteById(1)).thenReturn(0);
        assertThrows(IllegalArgumentException.class, () -> service.deleteComm(1));
        verifyNoInteractions(likes);
    }
}
