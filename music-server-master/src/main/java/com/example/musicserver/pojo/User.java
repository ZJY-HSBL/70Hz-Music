package com.example.musicserver.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

@Data
@TableName("user")
public class User implements Serializable {

    @TableId(value = "user_id", type = IdType.AUTO)
    private Integer userId;

    @TableField("user_name")
    private String userName;

    @TableField("account")
    private String account;

    @TableField("password")
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @ToString.Exclude
    private String password;

    @TableField("user_phone")
    private String userPhone;

    @TableField("user_style")
    private String userStyle;

    @TableField("situ_model")
    private String model;

    @TableField("user_area")
    private String userArea;

    @TableField("user_details")
    private String userDetails;

    @TableField("user_gender")
    private Integer userGender;

    @TableField("user_birth")
    private Date userBirth;

    @TableField("user_photo")
    private String userPhoto;

    @TableField("create_time")
    private Date createTime;

    @TableField("update_time")
    private Date updateTime;

    @TableField(exist = false)
    private List<Lists> list;
}
