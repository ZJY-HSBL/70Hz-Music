package com.example.musicserver.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
@TableName("singer")
public class Singer implements Serializable {

    @TableId(value = "singer_id", type = IdType.AUTO)
    private Integer singerId;

    @TableField("singer_name")
    private String singerName;

    @TableField("sex")
    private Byte sex;

    @TableField("singer_photo")
    private String singerPhoto;

    @TableField("location")
    private String location;

    @TableField("singer_details")
    private String singerDetails;

    @TableField("singer_type")
    private String singerType;

    @TableField(exist = false)
    private List<Song> song;

    @TableField(exist = false)
    private List<Album> album;
}
