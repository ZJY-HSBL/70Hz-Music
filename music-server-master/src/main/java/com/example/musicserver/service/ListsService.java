package com.example.musicserver.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.musicserver.mapper.ListsMapper;
import com.example.musicserver.pojo.Lists;
import com.example.musicserver.utils.Pagination;
import com.example.musicserver.utils.TimeFormats;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ListsService {

    private final ListsMapper listsMapper;

    public int isCol(int listId, int userId) {
        return listsMapper.isCol(listId, userId);
    }

    @Transactional
    public void addCol(int listId, int userId) {
        Assert.notNull(listsMapper.lockPlaylist(listId), "歌单不存在");
        if (listsMapper.isCol(listId, userId) == 0) listsMapper.addCol(listId, userId);
    }

    public void delCol(int listId, int userId) {
        listsMapper.delCol(listId, userId);
    }

    public List<Lists> queryLists(int startIndex, int pageSize) {
        return listsMapper.queryLists(startIndex, pageSize);
    }

    public List<Lists> queryListsByType(int startIndex, int pageSize, String listType) {
        return listsMapper.queryListsByType(startIndex, pageSize, listType);
    }

    public List<Lists> queryUserLikeSong(int userId) {
        return listsMapper.queryUserLikeSong(userId);
    }

    public List<Lists> queryListByName(String listName) {
        return listsMapper.queryListByName(listName);
    }

    public List<Lists> topLists() {
        return listsMapper.topLists();
    }

    public List<Lists> rankTopLists() {
        return listsMapper.rankTopLists();
    }

    public List<Lists> rankYearLists() {
        return listsMapper.rankYearLists();
    }

    public List<Lists> colListsByUserId(int userId) {
        return listsMapper.colListsByUserId(userId);
    }

    public List<Lists> queryListsByUserId(int userId) {
        return listsMapper.queryListsByUserId(userId);
    }

    public int countOfList() {
        return listsMapper.countOfList();
    }

    public int countOfListByType(String listType) {
        return listsMapper.countOfListByType(listType);
    }

    @Transactional
    public Lists queryListById(int listId) {
        listsMapper.incrementPlayNum(listId);
        return listsMapper.queryListById(listId);
    }

    public int addLists(Lists lists) {
        if (lists.getListType() == null || lists.getListType().isBlank()) lists.setListType("私藏");
        return listsMapper.addLists(lists);
    }

    public void putLists(Lists lists) {
        listsMapper.putLists(lists);
    }

    public void addSongList(Lists lists) {
        Assert.hasText(lists.getListTitle(), "歌单标题不能为空");
        lists.setCreateTime(TimeFormats.now());
        listsMapper.insert(lists);
    }

    public enum Category {
        PLAYLIST,
        RANKING
    }

    private static final List<String> RANKING_TYPES = List.of("声入人心榜", "特色音乐榜");

    public IPage<Lists> page(int pageNum, int pageSize, String title, Category category) {
        QueryWrapper<Lists> query = new QueryWrapper<>();
        query.like(StringUtils.hasText(title), "list_title", title);
        if (category == Category.RANKING) {
            query.in("list_type", RANKING_TYPES);
        } else {
            query.and(group -> group.isNull("list_type").or().notIn("list_type", RANKING_TYPES));
        }
        return listsMapper.selectPage(
                Pagination.of(pageNum, pageSize), query.orderByDesc("list_id"));
    }

    public Lists selectSongListById(Integer id) {
        return listsMapper.selectById(id);
    }

    @Transactional
    public void deleteSongList(Integer id) {
        Assert.isTrue(id != null && id > 0 && listsMapper.deleteById(id) == 1, "记录不存在");
        listsMapper.deleteTrackLinks(id);
        listsMapper.deleteCollectionLinks(id);
    }

    public void updateSongList(Lists lists) {
        lists.setUpdateTime(TimeFormats.now());
        Assert.isTrue(listsMapper.updateById(lists) == 1, "记录不存在");
    }

    public List<Lists> selectAllSongList() {
        return listsMapper.selectList(null);
    }

    public List<Map<String, Object>> getAllSongListByKeywords(String keywords) {
        return listsMapper.getAllSongListByKeywords(keywords);
    }
}
