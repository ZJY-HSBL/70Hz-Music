package com.example.musicserver.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import java.util.Objects;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:admin_test;MODE=MySQL;DB_CLOSE_DELAY=-1",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa",
    "spring.datasource.password="
})
@Transactional
class AdminWriteTest {
    @Autowired JdbcTemplate db;
    @Autowired WebApplicationContext context;
    private MockMvc api;
    private final MockHttpSession admin = new MockHttpSession();

    @BeforeEach
    void setUp() throws Exception {
        try (var connection = Objects.requireNonNull(db.getDataSource()).getConnection()) {
            assertTrue(connection.getMetaData().getURL().startsWith("jdbc:h2:mem:admin_test"));
        }
        api = MockMvcBuilders.webAppContextSetup(context).build();
        admin.setAttribute(SessionAccess.ADMIN, "test-admin");
        db.execute("""
                CREATE TABLE IF NOT EXISTS style (
                    style_id INT PRIMARY KEY, style_name VARCHAR(40), is_show INT,
                    create_time VARCHAR(30), update_time VARCHAR(30))
                """);
        db.execute("""
                CREATE TABLE IF NOT EXISTS album (
                    album_id INT PRIMARY KEY, album_name VARCHAR(100), album_img VARCHAR(200),
                    album_time VARCHAR(30), update_time VARCHAR(30))
                """);
    }

    @Test
    void switchUpdatesOnlyTheSelectedEntryAndPreservesName() throws Exception {
        db.update("INSERT INTO style (style_id,style_name,is_show) VALUES (1,'流行',1),(2,'古典',1)");
        api.perform(post("/style/updateStyle").session(admin).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"styleId\":1,\"isShow\":0}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("1"));
        assertEquals(0, db.queryForObject(
                "SELECT is_show FROM style WHERE style_id=1 AND style_name='流行'", Integer.class));
        assertEquals(1, db.queryForObject("SELECT is_show FROM style WHERE style_id=2", Integer.class));
    }

    @Test
    void albumEditKeepsCoverAndReleaseDateSeparate() throws Exception {
        db.update("INSERT INTO album (album_id,album_name,album_img) VALUES (1,'旧名','/cover.png')");
        api.perform(post("/album/updateAlbum").session(admin).contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"albumId":1,"albumName":"新名","albumTime":"2025-03-14"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("1"));
        assertEquals("/cover.png", db.queryForObject(
                "SELECT album_img FROM album WHERE album_name='新名' AND album_time='2025-03-14'",
                String.class));
    }

    @Test
    void guestCannotChangeVisibility() throws Exception {
        db.update("INSERT INTO style (style_id,style_name,is_show) VALUES (1,'流行',1)");
        api.perform(post("/style/updateStyle").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"styleId\":1,\"isShow\":0}"))
                .andExpect(status().isUnauthorized());
        assertEquals(1, db.queryForObject("SELECT is_show FROM style WHERE style_id=1", Integer.class));
    }
}
