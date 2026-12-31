package com.example.musicserver.recommendation;

import static org.assertj.core.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;

import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.List;

class RecommendationEngineTest {
    private final RecommendationEngine engine = new RecommendationEngine();

    @Test
    void choosesHighestJaccardScoreIgnoringDuplicatesAndOwnedItems() {
        var match =
                engine.nearest(
                        1,
                        List.of(
                                new Preference(1, 10),
                                new Preference(1, 20),
                                new Preference(2, 10),
                                new Preference(2, 40),
                                new Preference(3, 20),
                                new Preference(3, 30),
                                new Preference(3, 10),
                                new Preference(3, 30)));
        assertThat(match.similarity()).isCloseTo(2.0 / 3, within(1e-9));
        assertThat(match.itemIds()).containsExactly(30);
    }

    @Test
    void coldStartAndDisjointHistoriesHaveNoNeighbor() {
        assertThat(engine.nearest(1, List.of()).similarity()).isZero();
        assertThat(engine.nearest(1, List.of(new Preference(1, 1), new Preference(2, 2))).itemIds())
                .isEmpty();
    }

    @Test
    void equalScoresUseStableNeighborOrder() {
        var match =
                engine.nearest(
                        1,
                        List.of(
                                new Preference(1, 1),
                                new Preference(3, 1),
                                new Preference(3, 3),
                                new Preference(2, 1),
                                new Preference(2, 2)));
        assertThat(match.itemIds()).containsExactly(2);
    }

    @Test
    void insufficientOrRepeatedCandidatesNeverCauseARetryLoop() {
        record Item(int id, String name) {}
        var first = new Item(1, "first");
        var other = new Item(2, "second");
        assertTimeoutPreemptively(
                Duration.ofSeconds(1),
                () -> {
                    assertThat(
                                    engine.combine(
                                            Item::id,
                                            List.of(first),
                                            List.of(new Item(1, "duplicate"), other),
                                            List.of()))
                            .containsExactly(first, other);
                });
    }

    @Test
    void capsLargeCandidatePoolsAtTen() {
        var ids = java.util.stream.IntStream.range(0, 100).boxed().toList();
        assertThat(engine.combine(i -> i, ids)).containsExactlyElementsOf(ids.subList(0, 10));
    }
}
