package com.ydstadium.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ydstadium.entity.MemberCourse;

import java.util.List;
import java.util.Map;

public interface MemberCourseService extends IService<MemberCourse> {

    boolean enroll(MemberCourse memberCourse);

    boolean consumeHour(Long memberCourseId);

    boolean updateHours(Long memberCourseId, Integer totalHours, Integer usedHours);

    List<Map<String, Object>> getMemberCourses(Long memberId);
}