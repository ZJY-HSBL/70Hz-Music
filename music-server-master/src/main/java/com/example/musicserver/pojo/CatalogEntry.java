package com.example.musicserver.pojo;

import com.baomidou.mybatisplus.annotation.TableField;

import lombok.Data;

import java.io.Serializable;

@Data
public abstract class CatalogEntry implements Serializable {
    @TableField("is_show")
    private Integer isShow;

    @TableField("create_time")
    private String createTime;

    @TableField("update_time")
    private String updateTime;

    public abstract Integer id();

    public abstract String name();
}
