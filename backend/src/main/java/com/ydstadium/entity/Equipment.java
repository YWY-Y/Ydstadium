package com.ydstadium.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("equipment")
public class Equipment {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;

    private Integer type;

    private Integer quantity;

    private Integer status;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
