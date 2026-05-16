package com.ydstadium.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ydstadium.entity.Coach;
import com.ydstadium.entity.Course;
import com.ydstadium.entity.Member;
import com.ydstadium.entity.MemberCourse;
import com.ydstadium.entity.Venue;
import com.ydstadium.mapper.CoachMapper;
import com.ydstadium.mapper.CourseMapper;
import com.ydstadium.mapper.MemberCourseMapper;
import com.ydstadium.mapper.MemberMapper;
import com.ydstadium.service.MemberCourseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class MemberCourseServiceImpl extends ServiceImpl<MemberCourseMapper, MemberCourse> implements MemberCourseService {

    @Autowired
    private CourseMapper courseMapper;

    @Autowired
    private CoachMapper coachMapper;

    @Autowired
    private MemberMapper memberMapper;

    @Override
    public boolean enroll(MemberCourse memberCourse) {
        if (memberCourse.getEnrollTime() == null) {
            memberCourse.setEnrollTime(LocalDateTime.now());
        }
        if (memberCourse.getStatus() == null) {
            memberCourse.setStatus(1);
        }
        if (memberCourse.getTotalHours() == null) {
            memberCourse.setTotalHours(0);
        }
        if (memberCourse.getUsedHours() == null) {
            memberCourse.setUsedHours(0);
        }

        LambdaQueryWrapper<MemberCourse> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MemberCourse::getMemberId, memberCourse.getMemberId())
                .eq(MemberCourse::getCourseId, memberCourse.getCourseId())
                .eq(MemberCourse::getStatus, 1);
        MemberCourse existing = getOne(wrapper);
        if (existing != null) {
            existing.setTotalHours(existing.getTotalHours() + memberCourse.getTotalHours());
            return updateById(existing);
        }

        return save(memberCourse);
    }

    @Override
    public boolean consumeHour(Long memberCourseId) {
        MemberCourse mc = getById(memberCourseId);
        if (mc == null) {
            throw new IllegalArgumentException("会员课程记录不存在");
        }
        int remaining = (mc.getTotalHours() == null ? 0 : mc.getTotalHours())
                - (mc.getUsedHours() == null ? 0 : mc.getUsedHours());
        if (remaining <= 0) {
            throw new IllegalArgumentException("该课程课时已用完");
        }
        mc.setUsedHours((mc.getUsedHours() == null ? 0 : mc.getUsedHours()) + 1);
        return updateById(mc);
    }

    @Override
    public boolean updateHours(Long memberCourseId, Integer totalHours, Integer usedHours) {
        MemberCourse mc = getById(memberCourseId);
        if (mc == null) {
            throw new IllegalArgumentException("会员课程记录不存在");
        }
        if (totalHours != null) mc.setTotalHours(totalHours);
        if (usedHours != null) mc.setUsedHours(usedHours);
        return updateById(mc);
    }

    @Override
    public List<Map<String, Object>> getMemberCourses(Long memberId) {
        List<MemberCourse> records = list(
                new LambdaQueryWrapper<MemberCourse>()
                        .eq(MemberCourse::getMemberId, memberId)
                        .eq(MemberCourse::getStatus, 1)
                        .orderByDesc(MemberCourse::getEnrollTime)
        );

        List<Map<String, Object>> result = new ArrayList<>();
        for (MemberCourse mc : records) {
            Map<String, Object> item = new HashMap<>();
            item.put("memberCourseId", mc.getId());
            item.put("memberId", mc.getMemberId());
            item.put("courseId", mc.getCourseId());
            item.put("totalHours", mc.getTotalHours() == null ? 0 : mc.getTotalHours());
            item.put("usedHours", mc.getUsedHours() == null ? 0 : mc.getUsedHours());
            item.put("remainingHours", (mc.getTotalHours() == null ? 0 : mc.getTotalHours())
                    - (mc.getUsedHours() == null ? 0 : mc.getUsedHours()));
            item.put("enrollTime", mc.getEnrollTime());
            item.put("expireTime", mc.getExpireTime());

            Course course = courseMapper.selectById(mc.getCourseId());
            if (course != null) {
                item.put("courseName", course.getName());
                item.put("courseType", course.getCourseType());
                Coach coach = coachMapper.selectById(course.getCoachId());
                item.put("coachName", coach != null ? coach.getName() : "");
            }

            Member member = memberMapper.selectById(mc.getMemberId());
            if (member != null) {
                item.put("memberName", member.getName());
            }

            result.add(item);
        }
        return result;
    }
}