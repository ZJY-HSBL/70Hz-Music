package com.example.musicserver.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.example.musicserver.mapper.DashboardMapper;
import com.example.musicserver.mapper.DashboardMapper.Group;

import org.junit.jupiter.api.Test;

import java.util.List;

class DashboardServiceTest {
    private final DashboardMapper mapper = mock(DashboardMapper.class);
    private final DashboardService service = new DashboardService(mapper);

    @Test
    void multipleStylesCountOncePerLabelAndOncePerSong() {
        when(mapper.songStyles())
                .thenReturn(
                        List.of(
                                new Group("华语, 流行,华语", 3),
                                new Group("摇滚,其他", 1),
                                new Group("古典", 2),
                                new Group(null, 1)));
        var result = service.overview();
        assertEquals(7, result.totals().songs());
        assertEquals(3L, result.songStyles().get("华语"));
        assertEquals(3L, result.songStyles().get("流行"));
        assertEquals(1L, result.songStyles().get("摇滚"));
        assertEquals(3L, result.songStyles().get("其他"));
        assertEquals(0L, result.songStyles().get("民谣"));
    }

    @Test
    void unclassifiedProfilesStillContributeToTotals() {
        when(mapper.userGenders()).thenReturn(List.of(new Group("1", 4), new Group(null, 2)));
        when(mapper.singerGenders()).thenReturn(List.of(new Group("2", 2)));
        when(mapper.singerCountries()).thenReturn(List.of(new Group("中国", 1), new Group(null, 1)));
        when(mapper.albumCount()).thenReturn(8L);
        var result = service.overview();
        assertEquals(new DashboardService.Totals(6, 0, 8, 2, 0), result.totals());
        assertEquals(4L, result.userGenders().get("男"));
        assertEquals(2L, result.singerGenders().get("组合"));
        assertEquals(1L, result.countries().get("其他"));
    }
}
