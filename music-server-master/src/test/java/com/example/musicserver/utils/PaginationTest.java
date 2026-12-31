package com.example.musicserver.utils;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class PaginationTest {
    @Test
    void rejectsInvalidLimitsAndOffsetOverflow() {
        assertEquals(20, Pagination.offset(3, 10));
        assertThrows(IllegalArgumentException.class, () -> Pagination.offset(0, 10));
        assertThrows(IllegalArgumentException.class, () -> Pagination.of(1, 501));
        assertThrows(IllegalArgumentException.class, () -> Pagination.of(Integer.MAX_VALUE, 500));
    }
}
