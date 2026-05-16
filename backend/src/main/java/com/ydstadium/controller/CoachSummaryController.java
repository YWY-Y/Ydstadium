package com.ydstadium.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ydstadium.common.Result;
import com.ydstadium.entity.*;
import com.ydstadium.service.*;
import com.ydstadium.vo.*;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/coach-summary")
public class CoachSummaryController {

    @Resource
    private CoachService coachService;

    @Resource
    private CourseService courseService;

    @Resource
    private BookingService bookingService;

    @Resource
    private MemberService memberService;

    @GetMapping("/coaches")
    public Result<List<Coach>> getCoaches() {
        List<Coach> coaches = coachService.list(new LambdaQueryWrapper<Coach>().eq(Coach::getStatus, 1));
        return Result.success(coaches);
    }

    @GetMapping("/summary/{coachId}")
    public Result<CoachSummaryVO> getSummary(@PathVariable Long coachId) {
        Coach coach = coachService.getById(coachId);
        if (coach == null) {
            return Result.error("教练不存在");
        }

        List<Course> courses = courseService.list(
            new LambdaQueryWrapper<Course>().eq(Course::getCoachId, coachId)
        );

        List<CourseMemberVO> courseMemberList = new ArrayList<>();
        for (Course course : courses) {
            List<Booking> bookings = bookingService.list(
                new LambdaQueryWrapper<Booking>().eq(Booking::getCourseId, course.getId())
            );

            Set<Long> memberIds = bookings.stream()
                .map(Booking::getMemberId)
                .collect(Collectors.toSet());

            List<Member> members = new ArrayList<>();
            if (!memberIds.isEmpty()) {
                members = memberService.listByIds(memberIds);
            }
            List<MemberSimpleVO> memberSimpleList = members.stream()
                .map(m -> {
                    MemberSimpleVO vo = new MemberSimpleVO();
                    BeanUtils.copyProperties(m, vo);
                    return vo;
                })
                .collect(Collectors.toList());

            CourseMemberVO courseMemberVO = new CourseMemberVO();
            courseMemberVO.setCourseId(course.getId());
            courseMemberVO.setCourseName(course.getName());
            courseMemberVO.setCourseType(course.getCourseType());
            courseMemberVO.setTotalBookings(memberSimpleList.size());
            courseMemberVO.setMembers(memberSimpleList);
            courseMemberList.add(courseMemberVO);
        }

        CoachSummaryVO summary = new CoachSummaryVO();
        summary.setCoachId(coach.getId());
        summary.setCoachName(coach.getName());
        summary.setPhone(coach.getPhone());
        summary.setTotalCourses(courses.size());
        summary.setCourses(courseMemberList);

        return Result.success(summary);
    }
}
