package com.example.musicserver.pojo;

import com.baomidou.mybatisplus.annotation.*;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("style")
public class Style extends CatalogEntry {
    @TableId(value = "style_id", type = IdType.AUTO)
    private Integer styleId;

    @TableField("style_name")
    private String styleName;

    @Override
    public Integer id() {
        return styleId;
    }

    @Override
    public String name() {
        return styleName;
    }
}
