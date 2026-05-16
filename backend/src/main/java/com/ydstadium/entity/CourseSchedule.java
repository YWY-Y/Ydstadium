package com.ydstadium.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalTime;
import java.time.LocalDateTime;

@Data
@TableName("course_schedule")
public class CourseSchedule {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long courseId;

    private Integer dayOfWeek;

    private LocalTime startTime;

    private LocalTime endTime;

    private Long venueId;

    private Integer status;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}