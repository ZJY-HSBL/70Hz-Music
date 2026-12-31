package com.example.musicserver.utils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public final class TimeFormats {
    private static final DateTimeFormatter SQL_TIME =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private TimeFormats() {}

    public static String now() {
        return LocalDateTime.now().format(SQL_TIME);
    }
}
