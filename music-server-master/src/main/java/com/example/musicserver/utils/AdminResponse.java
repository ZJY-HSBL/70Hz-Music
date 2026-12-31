package com.example.musicserver.utils;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

/** 保持管理端现有的 code、message、data、total 字段。 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record AdminResponse<T>(String code, String message, T data, Long total) {
    public static AdminResponse<Void> success(String message) {
        return new AdminResponse<>("1", message, null, null);
    }

    public static <T> AdminResponse<T> failure(String message) {
        return new AdminResponse<>("0", message, null, null);
    }

    public static <T> AdminResponse<List<T>> list(List<T> rows) {
        return new AdminResponse<>("1", "查询成功", rows, (long) rows.size());
    }

    public static <T> AdminResponse<T> data(T data) {
        return new AdminResponse<>("1", "查询成功", data, null);
    }

    public static <T> AdminResponse<IPage<T>> page(IPage<T> page) {
        return new AdminResponse<>("1", "查询成功", page, page.getTotal());
    }
}
