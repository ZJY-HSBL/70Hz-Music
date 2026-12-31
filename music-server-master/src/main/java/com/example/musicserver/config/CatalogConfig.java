package com.example.musicserver.config;

import com.example.musicserver.mapper.*;
import com.example.musicserver.pojo.*;
import com.example.musicserver.service.CatalogService;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CatalogConfig {
    @Bean
    CatalogService<Type> types(TypeMapper mapper) {
        return new CatalogService<>(mapper, "type_id", "type_name", query -> {});
    }

    @Bean
    CatalogService<Style> styles(StyleMapper mapper) {
        return new CatalogService<>(
                mapper,
                "style_id",
                "style_name",
                query -> query.ne("style_name", "私藏").eq("is_show", 1));
    }

    @Bean
    CatalogService<Model> models(ModelMapper mapper) {
        return new CatalogService<>(mapper, "model_id", "model_name", query -> {});
    }
}
