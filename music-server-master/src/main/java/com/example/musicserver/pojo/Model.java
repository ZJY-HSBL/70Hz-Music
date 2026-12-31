package com.example.musicserver.pojo;

import com.baomidou.mybatisplus.annotation.*;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("model")
public class Model extends CatalogEntry {
    @TableId(value = "model_id", type = IdType.AUTO)
    private Integer modelId;

    @TableField("model_name")
    private String modelName;

    @Override
    public Integer id() {
        return modelId;
    }

    @Override
    public String name() {
        return modelName;
    }
}
