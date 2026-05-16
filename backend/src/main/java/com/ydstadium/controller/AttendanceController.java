package com.ydstadium.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ydstadium.common.Result;
import com.ydstadium.entity.Attendance;
import com.ydstadium.entity.Booking;
import com.ydstadium.entity.Course;
import com.ydstadium.entity.Member;
import com.ydstadium.service.AttendanceService;
import com.ydstadium.service.BookingService;
import com.ydstadium.service.CourseService;
import com.ydstadium.service.MemberService;
import com.ydstadium.vo.AttendanceVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Api(tags = "考勤管理")
@RestController
@RequestMapping("/api/attendance")
public class AttendanceController {

    @Autowired
    private AttendanceService attendanceService;
    @Autowired
    private MemberService memberService;
    @Autowired
    private BookingService bookingService;
    @Autowired
    private CourseService courseService;

    @ApiOperation("分页查询")
    @GetMapping("/page")
    public Result<Page<AttendanceVO>> page(@RequestParam(defaultValue = "1") Integer page,
                                           @RequestParam(defaultValue = "10") Integer pageSize,
                                           @RequestParam(required = false) Long memberId,
                                           @RequestParam(required = false) Long coachId) {
        LambdaQueryWrapper<Attendance> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(memberId != null, Attendance::getMemberId, memberId);

        if (coachId != null) {
            LambdaQueryWrapper<Course> courseWrapper = new LambdaQueryWrapper<>();
            courseWrapper.eq(Course::getCoachId, coachId);
            List<Long> courseIds = courseService.list(courseWrapper).stream().map(Course::getId).collect(Collectors.toList());
            if (courseIds.isEmpty()) {
                Page<AttendanceVO> emptyPage = new Page<>(page, pageSize, 0);
                emptyPage.setRecords(java.util.Collections.emptyList());
                return Result.success(emptyPage);
            }
            List<Long> bookingIds = bookingService.list(new LambdaQueryWrapper<Booking>().in(Booking::getCourseId, courseIds))
                    .stream().map(Booking::getId).collect(Collectors.toList());
            if (bookingIds.isEmpty()) {
                Page<AttendanceVO> emptyPage = new Page<>(page, pageSize, 0);
                emptyPage.setRecords(java.util.Collections.emptyList());
                return Result.success(emptyPage);
            }
            wrapper.in(Attendance::getBookingId, bookingIds);
        }

        wrapper.orderByAsc(Attendance::getId);
        Page<Attendance> attPage = attendanceService.page(new Page<>(page, pageSize), wrapper);

        Map<Long, String> memberMap = memberService.list().stream().collect(Collectors.toMap(Member::getId, Member::getName, (a, b) -> a));
        Map<Long, Booking> bookingMap = bookingService.list().stream().collect(Collectors.toMap(Booking::getId, b -> b, (a, b) -> a));

        Page<AttendanceVO> voPage = new Page<>(attPage.getCurrent(), attPage.getSize(), attPage.getTotal());
        List<AttendanceVO> voList = attPage.getRecords().stream().map(a -> {
            AttendanceVO vo = new AttendanceVO();
            vo.setId(a.getId());
            vo.setMemberId(a.getMemberId());
            vo.setBookingId(a.getBookingId());
            vo.setCheckInTime(a.getCheckInTime());
            vo.setCheckOutTime(a.getCheckOutTime());
            vo.setCreateTime(a.getCreateTime());
            vo.setMemberName(memberMap.getOrDefault(a.getMemberId(), ""));
            Booking booking = bookingMap.get(a.getBookingId());
            if (booking != null) {
                vo.setBookingInfo(booking.getBookingDate() + " " + booking.getTimeSlot());
            } else {
                vo.setBookingInfo("");
            }
            return vo;
        }).collect(Collectors.toList());
        voPage.setRecords(voList);
        return Result.success(voPage);
    }

    @ApiOperation("根据ID查询")
    @GetMapping("/{id}")
    public Result<Attendance> getById(@PathVariable Long id) {
        return Result.success(attendanceService.getById(id));
    }

    @ApiOperation("签到")
    @PostMapping("/sign")
    public Result<Boolean> sign(@RequestBody Attendance attendance) {
        boolean result = attendanceService.save(attendance);
        return Result.success(result);
    }

    @ApiOperation("签退")
    @PutMapping("/checkout/{id}")
    public Result<Boolean> checkOut(@PathVariable Long id) {
        try {
            boolean result = attendanceService.checkOut(id);
            return Result.success(result);
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }
    }

    @ApiOperation("修改")
    @PutMapping
    public Result<Boolean> update(@RequestBody Attendance attendance) {
        return Result.success(attendanceService.updateById(attendance));
    }

    @ApiOperation("删除")
    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        return Result.success(attendanceService.removeById(id));
    }
}
