package com.ydstadium.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("trial_booking")
public class TrialBooking {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;

    private String phone;

    private Long courseId;

    private Long venueId;

    private LocalDate bookingDate;

    private String timeSlot;

    private Integer status;

    private String remark;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
