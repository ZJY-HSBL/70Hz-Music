package com.example.musicserver.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;

import java.io.Serializable;

@Data
@TableName("songlist")
public class ListSong implements Serializable {

    @TableId(value = "songlist_id", type = IdType.AUTO)
    private Integer id;

    @TableField("songlist_songid")
    private Integer songId;

    @TableField("songlist_listid")
    private Integer songListId;
}
