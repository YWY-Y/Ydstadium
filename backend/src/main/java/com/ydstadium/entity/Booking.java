package com.ydstadium.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("booking")
public class Booking {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long memberId;

    private Long courseId;

    private Long venueId;

    private LocalDate bookingDate;

    private String timeSlot;

    private Integer status;

    private Integer totalHours;

    private Integer usedHours;

    private String remark;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
