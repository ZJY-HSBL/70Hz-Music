package com.example.musicserver.pojo;

import com.baomidou.mybatisplus.annotation.*;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("type")
public class Type extends CatalogEntry {
    @TableId(value = "type_id", type = IdType.AUTO)
    private Integer typeId;

    @TableField("type_name")
    private String typeName;

    @Override
    public Integer id() {
        return typeId;
    }

    @Override
    public String name() {
        return typeName;
    }
}
