package com.example.musicserver.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;

import java.io.Serializable;

@Data
@TableName("slide")
public class Slide implements Serializable {

    @TableId(value = "slide_id", type = IdType.AUTO)
    private Integer slideId;

    @TableField("slide_name")
    private String slideName;

    @TableField("slide_img")
    private String slideImg;

    @TableField("slide_albumid")
    private Integer slideAlbumId;

    @TableField("slide_valid")
    private Integer slideValid;

    @TableField("create_time")
    private String createTime;

    @TableField("update_time")
    private String updateTime;
}
