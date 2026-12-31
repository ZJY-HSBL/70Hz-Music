package com.example.musicserver.controller;

import lombok.extern.slf4j.Slf4j;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import java.io.IOException;
import java.util.Map;

@Slf4j
@RestControllerAdvice(basePackageClasses = MediaController.class)
public class ApiExceptionHandler {
    // 用户端读取 msg，管理端读取 message，兼容现有两种客户端。
    private Map<String, String> error(String message) {
        return Map.of("code", "0", "message", message, "msg", message);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public Map<String, String> invalid(IllegalArgumentException ex) {
        return error(ex.getMessage() == null ? "请求参数有误" : ex.getMessage());
    }

    @ExceptionHandler(DuplicateKeyException.class)
    public Map<String, String> duplicate() {
        return error("记录已存在");
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public Map<String, String> tooLarge() {
        return error("上传文件过大");
    }

    @ExceptionHandler(IOException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Map<String, String> storage(IOException ex) {
        log.error("媒体存储操作失败", ex);
        return error("文件操作失败，请检查服务日志");
    }
}
