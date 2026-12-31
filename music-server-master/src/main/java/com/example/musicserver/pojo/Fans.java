package com.example.musicserver.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;

import java.io.Serializable;

@Data
@TableName("fans")
public class Fans implements Serializable {

    @TableId(value = "fans_id", type = IdType.AUTO)
    private Integer fansId;

    @TableField("fans_type")
    private Integer fansType;

    @TableField("fans_focusid")
    private Integer fansFocusId;

    @TableField("fans_fansid")
    private Integer fansFansId;

    @TableField(exist = false)
    private User user;

    @TableField(exist = false)
    private Singer singer;
}
