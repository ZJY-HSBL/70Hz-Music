package com.example.musicserver.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;

import java.io.Serializable;

@Data
@TableName("comments")
public class Comments implements Serializable {

    @TableId(value = "comm_id", type = IdType.AUTO)
    private Integer commId;

    @TableField("comm_details")
    private String commDetails;

    @TableField("comm_time")
    private String commTime;

    @TableField("comm_userid")
    private Integer commUserId;

    @TableField("comm_targetid")
    private Integer commTargetId;

    @TableField("reply_targetuserid")
    private Integer replyTargetUserId;

    @TableField("comm_type")
    private Integer commType;

    @TableField("up")
    private Integer up;

    @TableField("is_show")
    private Integer isShow;

    @TableField(exist = false)
    private User user;

    @TableField(exist = false)
    private boolean liked;
}
