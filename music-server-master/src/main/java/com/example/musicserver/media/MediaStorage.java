package com.example.musicserver.media;

import com.example.musicserver.utils.Consts;

import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Component
@Slf4j
public class MediaStorage {
    public enum Kind {
        IMAGE("image", Set.of("jpg", "jpeg", "png", "webp", "gif", "bmp", "avif")),
        MUSIC("music", Set.of("mp3", "wav", "ogg", "aac", "flac", "m4a"));
        private final String directory;
        private final Set<String> extensions;

        Kind(String directory, Set<String> extensions) {
            this.directory = directory;
            this.extensions = extensions;
        }

        public static Kind parse(String type) {
            for (Kind kind : values()) if (kind.directory.equals(type)) return kind;
            throw new IllegalArgumentException("不支持的资源类型");
        }
    }

    private final Path root;

    public MediaStorage(@Value("${music.media-root:}") String configuredPath) {
        root =
                (configuredPath.isBlank()
                                ? Path.of(Consts.FILE_PATH, "file")
                                : Path.of(configuredPath))
                        .toAbsolutePath()
                        .normalize();
    }

    public Path root() {
        return root;
    }

    public String save(Kind kind, MultipartFile file) throws IOException {
        if (file.isEmpty()) throw new IllegalArgumentException("文件为空");
        String extension = StringUtils.getFilenameExtension(file.getOriginalFilename());
        if (extension == null || !kind.extensions.contains(extension.toLowerCase(Locale.ROOT)))
            throw new IllegalArgumentException("文件格式不受支持");

        Path directory = Files.createDirectories(root.resolve(kind.directory));
        String filename = UUID.randomUUID() + "." + extension.toLowerCase(Locale.ROOT);
        Path target = directory.resolve(filename);
        try {
            file.transferTo(target);
        } catch (IOException | RuntimeException ex) {
            discard(target);
            throw ex;
        }

        // 数据库更新失败时只清理本次新文件，旧文件可能被多个资源共用。
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(
                    new TransactionSynchronization() {
                        @Override
                        public void afterCompletion(int status) {
                            if (status == STATUS_ROLLED_BACK) discard(target);
                        }
                    });
        }
        return "/file/" + kind.directory + "/" + filename;
    }

    private void discard(Path file) {
        try {
            Files.deleteIfExists(file);
        } catch (IOException ex) {
            log.warn("清理未提交的上传文件失败 {}", file, ex);
        }
    }
}
