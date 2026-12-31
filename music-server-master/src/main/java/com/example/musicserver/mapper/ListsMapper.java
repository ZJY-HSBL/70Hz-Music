package com.example.musicserver.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.musicserver.pojo.Lists;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
public interface ListsMapper extends BaseMapper<Lists> {

    List<Lists> queryLists(@Param("startIndex") int startIndex, @Param("pageSize") int pageSize);

    List<Lists> queryListsByType(
            @Param("startIndex") int startIndex,
            @Param("pageSize") int pageSize,
            @Param("listType") String listType);

    List<Lists> topLists();

    List<Lists> rankTopLists();

    List<Lists> rankYearLists();

    List<Lists> queryListsByUserId(int userId);

    List<Lists> queryListByName(String listName);

    List<Lists> colListsByUserId(int userId);

    int isCol(@Param("listId") int listId, @Param("userId") int userId);

    void addCol(@Param("listId") int listId, @Param("userId") int userId);

    void delCol(@Param("listId") int listId, @Param("userId") int userId);

    int countOfList();

    int countOfListByType(@Param("listType") String listType);

    Lists queryListById(int listId);

    int addLists(Lists lists);

    void putLists(Lists lists);

    void incrementPlayNum(@Param("listId") int listId);

    List<Map<String, Object>> getAllSongListByKeywords(@Param("keywords") String keywords);

    List<Lists> queryListsByUserStyle(String userStyle);

    List<Lists> queryUserLikeSong(int userId);

    List<Lists> randomList();

    @Select(
            "SELECT list_id AS listId, list_type AS listType, list_userid AS listUserId "
                    + "FROM lists WHERE list_id = #{id} FOR UPDATE")
    Lists lockPlaylist(@Param("id") int id);

    @Select(
            "SELECT list_id FROM lists WHERE list_userid = #{userId} AND list_type = '收藏' ORDER BY"
                + " list_id LIMIT 1 FOR UPDATE")
    Integer lockFavoriteId(@Param("userId") int userId);

    @Delete("DELETE FROM songlist WHERE songlist_listid = #{id}")
    void deleteTrackLinks(@Param("id") int id);

    @Delete("DELETE FROM userlist WHERE userlist_listid = #{id}")
    void deleteCollectionLinks(@Param("id") int id);
}
