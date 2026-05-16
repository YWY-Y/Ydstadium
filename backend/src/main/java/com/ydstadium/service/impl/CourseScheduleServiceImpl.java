package com.ydstadium.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ydstadium.entity.Course;
import com.ydstadium.entity.CourseSchedule;
import com.ydstadium.entity.Venue;
import com.ydstadium.mapper.CourseMapper;
import com.ydstadium.mapper.CourseScheduleMapper;
import com.ydstadium.mapper.VenueMapper;
import com.ydstadium.service.CourseScheduleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class CourseScheduleServiceImpl extends ServiceImpl<CourseScheduleMapper, CourseSchedule> implements CourseScheduleService {

    @Autowired
    private CourseMapper courseMapper;

    @Autowired
    private VenueMapper venueMapper;

    private static final String[] WEEK_NAMES = {"", "周一", "周二", "周三", "周四", "周五", "周六", "周日"};

    @Override
    public List<Map<String, Object>> getSchedules(Long courseId) {
        List<CourseSchedule> schedules = list(
                new LambdaQueryWrapper<CourseSchedule>()
                        .eq(CourseSchedule::getCourseId, courseId)
                        .eq(CourseSchedule::getStatus, 1)
                        .orderByAsc(CourseSchedule::getDayOfWeek)
                        .orderByAsc(CourseSchedule::getStartTime)
        );

        List<Map<String, Object>> result = new ArrayList<>();
        for (CourseSchedule s : schedules) {
            Map<String, Object> item = new HashMap<>();
            item.put("id", s.getId());
            item.put("courseId", s.getCourseId());
            item.put("dayOfWeek", s.getDayOfWeek());
            item.put("dayName", s.getDayOfWeek() >= 1 && s.getDayOfWeek() <= 7 ? WEEK_NAMES[s.getDayOfWeek()] : "");
            item.put("startTime", s.getStartTime() != null ? s.getStartTime().toString() : "");
            item.put("endTime", s.getEndTime() != null ? s.getEndTime().toString() : "");
            item.put("venueId", s.getVenueId());
            item.put("status", s.getStatus());

            if (s.getVenueId() != null) {
                Venue venue = venueMapper.selectById(s.getVenueId());
                item.put("venueName", venue != null ? venue.getName() : "");
            }

            Course course = courseMapper.selectById(s.getCourseId());
            item.put("courseName", course != null ? course.getName() : "");

            result.add(item);
        }
        return result;
    }
}