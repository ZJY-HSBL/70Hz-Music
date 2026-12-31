package com.example.musicserver.controller;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.example.musicserver.pojo.User;
import com.example.musicserver.service.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class AuthControllerTest {
    private final UserService users = mock(UserService.class);
    private final SmsVerificationService sms = mock(SmsVerificationService.class);
    private final MockHttpSession session = new MockHttpSession();
    private MockMvc api;
    private final User user = new User();

    @BeforeEach
    void setup() {
        user.setUserId(7);
        user.setPassword("private");
        when(users.userById(7)).thenReturn(user);
        api =
                MockMvcBuilders.standaloneSetup(
                                new AuthController(users, mock(SongService.class), sms))
                        .build();
    }

    @Test
    void sessionRestoresProfileWithoutPasswordAndEndsOnLogout() throws Exception {
        when(users.login("member", "secret")).thenReturn(user);
        api.perform(
                        post("/user/login")
                                .session(session)
                                .contentType("application/json")
                                .content("{\"account\":\"member\",\"password\":\"secret\"}"))
                .andExpect(jsonPath("$.code").value("200"))
                .andExpect(jsonPath("$.data.user.password").doesNotExist())
                .andExpect(cookie().doesNotExist("password"));
        api.perform(get("/user/session").session(session))
                .andExpect(jsonPath("$.data.user.userId").value(7));
        api.perform(get("/user/logout").session(session)).andExpect(cookie().maxAge("password", 0));
        api.perform(get("/user/session").session(session))
                .andExpect(jsonPath("$.code").value("105"));
    }

    @Test
    void verifiedPhoneIsBoundToOneSessionAndCanOnlyBeUsedOnce() throws Exception {
        String phone = "13900000000";
        when(sms.verify(phone, "123456")).thenReturn(true);
        when(users.loginPhone(phone)).thenReturn(user);
        api.perform(
                        post("/user/validSMS")
                                .session(session)
                                .param("userPhone", phone)
                                .param("code", "123456"))
                .andExpect(jsonPath("$.code").value("200"));
        api.perform(get("/user/loginPhone").param("userPhone", phone))
                .andExpect(jsonPath("$.code").value("106"));
        api.perform(get("/user/loginPhone").session(session).param("userPhone", "13900000001"))
                .andExpect(jsonPath("$.code").value("106"));
        api.perform(get("/user/loginPhone").session(session).param("userPhone", phone))
                .andExpect(jsonPath("$.code").value("200"));
        api.perform(get("/user/loginPhone").session(session).param("userPhone", phone))
                .andExpect(jsonPath("$.code").value("106"));
        verify(users, times(1)).loginPhone(phone);
    }
}
