package com.example.musicserver.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;

import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(info = @Info(
        title = "音乐推荐平台 API",
        description = "用户端、管理端及协同过滤推荐接口",
        version = "2.0"))
public class OpenApiConfig {}
