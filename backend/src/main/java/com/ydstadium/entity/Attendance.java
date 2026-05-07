package com.ydstadium.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("attendance")
public class Attendance {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long memberId;

    private Long bookingId;

    private LocalDateTime checkInTime;

    private LocalDateTime checkOutTime;

    private LocalDateTime createTime;
}
