package com.example.musicserver.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;

import java.io.Serializable;

@Data
@TableName("song")
public class Song implements Serializable {

    @TableId(value = "song_id", type = IdType.AUTO)
    private Integer songId;

    @TableField("song_name")
    private String songName;

    @TableField("song_singer")
    private Integer songSinger;

    @TableField("song_filepath")
    private String songFilePath;

    @TableField("song_album")
    private Integer songAlbum;

    @TableField("song_lyc")
    private String songLyc;

    @TableField("create_time")
    private String createTime;

    @TableField("update_time")
    private String updateTime;

    @TableField("song_pic")
    private String pic;

    @TableField("play_count")
    private Integer playCount;

    @TableField("style")
    private String style;

    @TableField(exist = false)
    private Album album;

    @TableField(exist = false)
    private Singer singer;
}
