package com.example.musicserver.utils;

import java.nio.file.Files;
import java.nio.file.Path;

public final class Consts {
    private Consts() {}

    private static final Path SERVER_DIR = Path.of("music-server-master");
    public static final String FILE_PATH =
            (Files.isDirectory(SERVER_DIR.resolve("file")) ? SERVER_DIR : Path.of(""))
                    .toAbsolutePath()
                    .normalize()
                    .toString();
}
