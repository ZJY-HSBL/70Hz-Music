package com.example.musicserver.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;

import java.io.Serializable;

@Data
@TableName("likecomment")
public class LikeComments implements Serializable {

    @TableId(value = "likecomm_id", type = IdType.AUTO)
    private Integer likeCommId;

    @TableField("likecomm_userid")
    private Integer likeUserId;

    @TableField("likecomm_commid")
    private Integer commId;
}
