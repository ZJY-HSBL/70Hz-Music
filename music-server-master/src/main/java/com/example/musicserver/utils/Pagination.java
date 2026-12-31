package com.example.musicserver.utils;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

public final class Pagination {
    private Pagination() {}

    public static int offset(int page, int size) {
        long offset = ((long) page - 1) * size;
        if (page < 1 || size < 1 || size > 500 || offset > Integer.MAX_VALUE)
            throw new IllegalArgumentException("页码须为正数，每页允许 1 至 500 条");
        return (int) offset;
    }

    public static <T> Page<T> of(int page, int size) {
        offset(page, size);
        return new Page<>(page, size);
    }
}
