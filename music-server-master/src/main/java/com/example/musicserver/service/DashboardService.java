package com.example.musicserver.service;

import com.example.musicserver.mapper.DashboardMapper;
import com.example.musicserver.mapper.DashboardMapper.Group;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
public class DashboardService {
    private final DashboardMapper dashboard;

    private static final List<String> STYLES = List.of("华语", "粤语", "欧美", "日韩", "摇滚", "民谣", "流行");
    private static final List<String> COUNTRIES = List.of("中国", "韩国", "日本", "美国", "英国", "法国");

    public record Totals(long users, long songs, long albums, long singers, long playlists) {}

    public record Overview(
            Totals totals,
            Map<String, Long> userGenders,
            Map<String, Long> singerGenders,
            Map<String, Long> userStyles,
            Map<String, Long> songStyles,
            Map<String, Long> playlistStyles,
            Map<String, Long> countries) {}

    @Transactional(readOnly = true)
    public Overview overview() {
        var users = dashboard.userGenders();
        var singers = dashboard.singerGenders();
        var songs = dashboard.songStyles();
        var playlists = dashboard.playlistStyles();
        // 多标签记录会进入多个图表分组，总量必须使用拆分前的行数。
        var totals =
                new Totals(
                        total(users),
                        total(songs),
                        dashboard.albumCount(),
                        total(singers),
                        total(playlists));
        return new Overview(
                totals,
                genders(users, List.of("女", "男")),
                genders(singers, List.of("女", "男", "组合", "不明")),
                distribution(dashboard.userStyles(), STYLES),
                distribution(songs, STYLES),
                distribution(playlists, STYLES),
                distribution(dashboard.singerCountries(), COUNTRIES));
    }

    private static long total(List<Group> groups) {
        return groups.stream().mapToLong(Group::total).sum();
    }

    private static Map<String, Long> genders(List<Group> groups, List<String> labels) {
        Map<String, Long> counts = new LinkedHashMap<>();
        for (int i = 0; i < labels.size(); i++) {
            String code = String.valueOf(i);
            long count =
                    groups.stream()
                            .filter(group -> code.equals(group.category()))
                            .mapToLong(Group::total)
                            .sum();
            counts.put(labels.get(i), count);
        }
        return counts;
    }

    private static Map<String, Long> distribution(List<Group> groups, List<String> labels) {
        Map<String, Long> counts = new LinkedHashMap<>();
        labels.forEach(label -> counts.put(label, 0L));
        long other = 0;
        for (var group : groups) {
            Set<String> tags = new HashSet<>();
            for (String tag : Objects.toString(group.category(), "").split(",")) {
                if (counts.containsKey(tag.trim())) tags.add(tag.trim());
            }
            if (tags.isEmpty()) other += group.total();
            else tags.forEach(tag -> counts.merge(tag, group.total(), Long::sum));
        }
        counts.put("其他", other);
        return counts;
    }
}
