package com.example.musicserver.config;

import com.example.musicserver.media.MediaStorage;
import com.example.musicserver.utils.Consts;

import lombok.RequiredArgsConstructor;

import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.resource.PathResourceResolver;

import java.io.IOException;
import java.util.Map;

@Configuration
@RequiredArgsConstructor
public class FileConfig implements WebMvcConfigurer {
    private final MediaStorage storage;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {

        // 内置tomcat配置虚拟目录映射
        // 图片地址
        registry.addResourceHandler("/file/image/**")
                .addResourceLocations(new FileSystemResource(storage.root() + "/image/"))
                .resourceChain(false)
                .addResolver(
                        new MediaResolver(
                                storage.root(),
                                Map.of(
                                        "봄 사랑 벚꽃 말고 (除了春天爱情和樱花).jpg", "除了春天爱情和樱花.jpg",
                                        "삐삐 (BBIBBI).jpg", "BBIBBI.jpg",
                                        "学友热.jpg", "学友. 热.jpg",
                                        "1650642422129Jay.jpg", "Jay.jpg")));

        // 歌曲地址
        registry.addResourceHandler("/file/music/**")
                .addResourceLocations(new FileSystemResource(storage.root() + "/music/"))
                .resourceChain(false)
                .addResolver(
                        new MediaResolver(
                                storage.root(), Map.of("周杰伦 - 夜的第七章.mp3", "夜的第七章 - 周杰伦、潘儿.mp3")));

        // 歌曲图片地址
        registry.addResourceHandler("/img/songPic/**")
                .addResourceLocations(new FileSystemResource(Consts.FILE_PATH + "/img/songPic/"));

        // 歌单图片地址
        registry.addResourceHandler("/img/songListPic/**")
                .addResourceLocations(
                        new FileSystemResource(Consts.FILE_PATH + "/img/songListPic/"));

        // 客户端头像地址
        registry.addResourceHandler("/img/avatar/**")
                .addResourceLocations(new FileSystemResource(Consts.FILE_PATH + "/img/avatar/"));
    }

    // SQL 和随包资源使用了不同的文件名。优先读取原路径，不改动数据库和用户文件。
    private static class MediaResolver extends PathResourceResolver {
        private final Map<String, String> aliases;
        private final Resource legacy;

        MediaResolver(java.nio.file.Path root, Map<String, String> aliases) {
            legacy = new FileSystemResource(root + "/");
            this.aliases = aliases;
        }

        @Override
        protected Resource getResource(String path, Resource location) throws IOException {
            Resource original = super.getResource(path, location);
            if (original != null) return original;
            if (aliases.containsKey(path)) return super.getResource(aliases.get(path), location);
            if (!path.endsWith(".mp3")
                    || path.contains("/")
                    || path.contains("\\")
                    || path.contains(":")) {
                return null;
            }
            String[] parts = path.substring(0, path.length() - 4).split(" - ", 2);
            if (parts.length != 2) return null;
            String reversed = parts[1] + " - " + parts[0] + ".mp3";
            Resource song = super.getResource(reversed, location);
            if (song != null) return song;
            // 早期版本将部分 MP3 放在 file 目录，仅尝试匹配同名歌曲。

            song = super.getResource(reversed, legacy);
            return song != null
                    ? song
                    : super.getResource(parts[0] + "-" + parts[1] + ".mp3", legacy);
        }
    }
}
