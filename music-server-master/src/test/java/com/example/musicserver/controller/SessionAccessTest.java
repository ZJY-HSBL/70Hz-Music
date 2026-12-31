package com.example.musicserver.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.example.musicserver.pojo.Lists;
import com.example.musicserver.service.*;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.server.ResponseStatusException;

class SessionAccessTest {
    private final MockHttpServletRequest request = new MockHttpServletRequest();
    private final SessionAccess access = new SessionAccess(request);

    @Test
    void guestAndMemberCannotActAsAdmin() {
        assertThrows(ResponseStatusException.class, access::requireLogin);
        request.getSession().setAttribute(SessionAccess.USER_ID, 7);
        access.requireOwner(7);
        assertThrows(ResponseStatusException.class, () -> access.requireOwner(9));
        assertThrows(ResponseStatusException.class, access::requireAdmin);
    }

    @Test
    void adminLogoutKeepsPersonalSession() {
        request.getSession().setAttribute(SessionAccess.USER_ID, 7);
        request.getSession().setAttribute(SessionAccess.ADMIN, "admin");
        var controller =
                new AdminController(mock(AdminService.class), access, mock(DashboardService.class));
        assertEquals("admin", controller.session().data());
        controller.logout(request);
        assertThrows(ResponseStatusException.class, controller::session);
        assertEquals(7, access.requireUser());
    }

    @Test
    void playlistOwnershipIsReadFromTheDatabase() {
        var playlists = mock(ListsService.class);
        var controller = new ListsController(playlists, mock(ListSongService.class), access);
        request.getSession().setAttribute(SessionAccess.USER_ID, 7);
        var stored = new Lists();
        stored.setListUserId(9);
        when(playlists.selectSongListById(1)).thenReturn(stored);
        var supplied = new Lists();
        supplied.setListId(1);
        supplied.setListUserId(7);
        assertThrows(ResponseStatusException.class, () -> controller.putLists(supplied));
        verify(playlists, never()).putLists(any());
    }
}
