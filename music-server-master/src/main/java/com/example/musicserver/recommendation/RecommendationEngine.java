package com.example.musicserver.recommendation;

import java.util.*;
import java.util.function.Function;

/** 单近邻协同过滤。使用集合计算 Jaccard，相同分数优先选用户 ID 较小的邻居。 */
final class RecommendationEngine {
    static final int LIMIT = 10;

    record Match(double similarity, List<Integer> itemIds) {}

    Match nearest(int userId, List<Preference> history) {
        Map<Integer, Set<Integer>> favorites = new TreeMap<>();
        for (Preference row : history) {
            favorites.computeIfAbsent(row.userId(), unused -> new TreeSet<>()).add(row.itemId());
        }
        Set<Integer> mine = favorites.remove(userId);
        if (mine == null || mine.isEmpty()) return new Match(0, List.of());

        double best = 0;
        Set<Integer> neighbor = Set.of();
        for (Set<Integer> items : favorites.values()) {
            long common = items.stream().filter(mine::contains).count();
            double similarity = (double) common / (mine.size() + items.size() - common);
            if (similarity > best) {
                best = similarity;
                neighbor = items;
            }
        }
        return new Match(
                best, neighbor.stream().filter(id -> !mine.contains(id)).limit(LIMIT).toList());
    }

    /** 按来源优先级取前十个不同的 ID。候选不足时返回实际数量。 */
    @SafeVarargs
    final <T> List<T> combine(Function<T, Integer> id, List<T>... sources) {
        Map<Integer, T> selected = new LinkedHashMap<>();
        for (List<T> source : sources) {
            for (T item : source) {
                selected.putIfAbsent(id.apply(item), item);
                if (selected.size() == LIMIT) return List.copyOf(selected.values());
            }
        }
        return List.copyOf(selected.values());
    }
}
