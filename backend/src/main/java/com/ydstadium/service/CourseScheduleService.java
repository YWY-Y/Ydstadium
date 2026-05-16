package com.ydstadium.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ydstadium.entity.CourseSchedule;

import java.util.List;
import java.util.Map;

public interface CourseScheduleService extends IService<CourseSchedule> {

    List<Map<String, Object>> getSchedules(Long courseId);
}