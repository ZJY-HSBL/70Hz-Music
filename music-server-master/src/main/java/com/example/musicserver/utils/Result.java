package com.example.musicserver.utils;

import java.util.List;

public record Result<T>(String code, String msg, T data) {
    public static Result<Void> success() {
        return success(null);
    }

    public static <T> Result<T> success(T data) {
        return new Result<>("200", "成功", data);
    }

    public static <T> Result<T> error(String code, String message) {
        return new Result<>(code, message, null);
    }

    public record PageData<T>(List<T> list, int totalSize) {}

    public static <T> Result<PageData<T>> page(List<T> list, int count) {
        return success(new PageData<>(list, count));
    }
}
