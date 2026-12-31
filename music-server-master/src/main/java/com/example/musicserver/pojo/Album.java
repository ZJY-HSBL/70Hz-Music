package com.example.musicserver.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
@TableName("album")
public class Album implements Serializable {

    @TableId(value = "album_id", type = IdType.AUTO)
    private Integer albumId;

    @TableField("album_name")
    private String albumName;

    @TableField("album_singer")
    private Integer albumSinger;

    @TableField("album_details")
    private String albumDetails;

    @TableField("album_time")
    private String albumTime;

    @TableField("update_time")
    private String updateTime;

    @TableField("album_img")
    private String albumImg;

    @TableField(exist = false)
    private List<Song> song;

    @TableField(exist = false)
    private Singer singer;
}
