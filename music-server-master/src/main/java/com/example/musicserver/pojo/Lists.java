package com.example.musicserver.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
@TableName("lists")
public class Lists implements Serializable {

    @TableId(value = "list_id", type = IdType.AUTO)
    private Integer listId;

    @TableField("list_title")
    private String listTitle;

    @TableField("list_img")
    private String listImg;

    @TableField("list_userid")
    private Integer listUserId;

    @TableField("list_details")
    private String listDetails;

    @TableField("list_type")
    private String listType;

    @TableField("list_playnum")
    private Integer listPlayNum;

    @TableField("create_time")
    private String createTime;

    @TableField("update_time")
    private String updateTime;

    @TableField(exist = false)
    private List<Song> song;

    @TableField(exist = false)
    private User user;

    private static final String FAVORITES_TYPE = "收藏";

    public static Lists favoritesFor(Integer userId) {
        Lists favorites = new Lists();
        favorites.setListTitle("我喜欢的音乐");
        favorites.setListUserId(java.util.Objects.requireNonNull(userId));
        favorites.setListImg("/demo/cover-4.svg");
        favorites.setListType(FAVORITES_TYPE);
        return favorites;
    }

    @com.fasterxml.jackson.annotation.JsonIgnore
    public boolean isFavorites() {
        return FAVORITES_TYPE.equals(listType) && listUserId != null && listUserId > 0;
    }
}
