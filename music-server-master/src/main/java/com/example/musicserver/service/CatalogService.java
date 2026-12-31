package com.example.musicserver.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.musicserver.pojo.CatalogEntry;
import com.example.musicserver.utils.Pagination;
import com.example.musicserver.utils.TimeFormats;

import lombok.RequiredArgsConstructor;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.function.Consumer;

/** 类型、风格、情景模式共用相同的管理规则，字段和可见性策略仅在装配时指定。 */
@RequiredArgsConstructor
public class CatalogService<T extends CatalogEntry> {
    private final BaseMapper<T> mapper;
    private final String idColumn;
    private final String nameColumn;
    private final Consumer<QueryWrapper<T>> visibility;

    public List<T> available() {
        QueryWrapper<T> query = new QueryWrapper<>();
        visibility.accept(query);
        return mapper.selectList(query.orderByAsc(idColumn));
    }

    public IPage<T> page(int number, int size, String keyword) {
        QueryWrapper<T> query = new QueryWrapper<>();
        query.like(StringUtils.hasText(keyword), nameColumn, keyword).orderByDesc(idColumn);
        return mapper.selectPage(Pagination.of(number, size), query);
    }

    @Transactional
    public void create(T item) {
        if (item.id() != null || !StringUtils.hasText(item.name()))
            throw new IllegalArgumentException("请输入名称");
        validate(item);
        item.setCreateTime(TimeFormats.now());
        item.setUpdateTime(null);
        mapper.insert(item);
    }

    @Transactional
    public void update(T item) {
        if (item.id() == null || item.id() < 1) throw new IllegalArgumentException("缺少记录 ID");
        if (item.name() == null && item.getIsShow() == null)
            throw new IllegalArgumentException("缺少修改内容");
        validate(item);
        item.setCreateTime(null);
        item.setUpdateTime(TimeFormats.now());
        if (mapper.updateById(item) == 0) throw new IllegalArgumentException("记录不存在");
    }

    private void validate(T item) {
        if (item.getIsShow() != null && item.getIsShow() != 0 && item.getIsShow() != 1)
            throw new IllegalArgumentException("启用状态无效");
        if (item.name() == null) return;
        if (!StringUtils.hasText(item.name())) throw new IllegalArgumentException("名称不能为空");
        QueryWrapper<T> sameName =
                new QueryWrapper<T>()
                        .eq(nameColumn, item.name())
                        .ne(item.id() != null, idColumn, item.id());
        if (mapper.selectCount(sameName) > 0) throw new IllegalArgumentException("该名称已存在");
    }

    public boolean delete(int id) {
        return id > 0 && mapper.deleteById(id) == 1;
    }
}
