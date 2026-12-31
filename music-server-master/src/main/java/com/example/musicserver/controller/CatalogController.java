package com.example.musicserver.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.musicserver.pojo.*;
import com.example.musicserver.service.CatalogService;
import com.example.musicserver.utils.AdminResponse;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class CatalogController {
    private final CatalogService<Type> types;
    private final CatalogService<Style> styles;
    private final CatalogService<Model> models;

    private final SessionAccess access;

    @GetMapping("/type/allType")
    public AdminResponse<List<Type>> allType() {
        return AdminResponse.data(types.available());
    }

    @GetMapping("/type/allTypePage")
    public AdminResponse<IPage<Type>> pageType(int pageNum, int pageSize, String typeName) {
        access.requireAdmin();
        return AdminResponse.page(types.page(pageNum, pageSize, typeName));
    }

    @PostMapping("/type/addType")
    public AdminResponse<Void> createType(@RequestBody Type item) {
        access.requireAdmin();
        types.create(item);
        return AdminResponse.success("添加成功");
    }

    @PostMapping("/type/updateType")
    public AdminResponse<Void> updateType(@RequestBody Type item) {
        access.requireAdmin();
        types.update(item);
        return AdminResponse.success("修改成功");
    }

    @GetMapping("/type/deleteAType")
    public AdminResponse<Void> deleteType(@RequestParam int id) {
        access.requireAdmin();
        return types.delete(id) ? AdminResponse.success("删除成功") : AdminResponse.failure("记录不存在");
    }

    @GetMapping("/style/allStyle")
    public AdminResponse<List<Style>> allStyle() {
        return AdminResponse.data(styles.available());
    }

    @GetMapping("/style/allStylePage")
    public AdminResponse<IPage<Style>> pageStyle(int pageNum, int pageSize, String styleName) {
        access.requireAdmin();
        return AdminResponse.page(styles.page(pageNum, pageSize, styleName));
    }

    @PostMapping("/style/addStyle")
    public AdminResponse<Void> createStyle(@RequestBody Style item) {
        access.requireAdmin();
        styles.create(item);
        return AdminResponse.success("添加成功");
    }

    @PostMapping("/style/updateStyle")
    public AdminResponse<Void> updateStyle(@RequestBody Style item) {
        access.requireAdmin();
        styles.update(item);
        return AdminResponse.success("修改成功");
    }

    @GetMapping("/style/deleteAStyle")
    public AdminResponse<Void> deleteStyle(@RequestParam int id) {
        access.requireAdmin();
        return styles.delete(id) ? AdminResponse.success("删除成功") : AdminResponse.failure("记录不存在");
    }

    @GetMapping("/model/allModel")
    public AdminResponse<List<Model>> allModel() {
        return AdminResponse.data(models.available());
    }

    @GetMapping("/model/allModelPage")
    public AdminResponse<IPage<Model>> pageModel(int pageNum, int pageSize, String modelName) {
        access.requireAdmin();
        return AdminResponse.page(models.page(pageNum, pageSize, modelName));
    }

    @PostMapping("/model/addModel")
    public AdminResponse<Void> createModel(@RequestBody Model item) {
        access.requireLogin();
        models.create(item);
        return AdminResponse.success("添加成功");
    }

    @PostMapping("/model/updateModel")
    public AdminResponse<Void> updateModel(@RequestBody Model item) {
        access.requireAdmin();
        models.update(item);
        return AdminResponse.success("修改成功");
    }

    @GetMapping("/model/deleteAModel")
    public AdminResponse<Void> deleteModel(@RequestParam int id) {
        access.requireAdmin();
        return models.delete(id) ? AdminResponse.success("删除成功") : AdminResponse.failure("记录不存在");
    }
}
