package com.ydstadium.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ydstadium.common.Result;
import com.ydstadium.entity.Booking;
import com.ydstadium.entity.Member;
import com.ydstadium.entity.Course;
import com.ydstadium.service.BookingService;
import com.ydstadium.service.MemberService;
import com.ydstadium.service.CourseService;
import com.ydstadium.service.impl.BookingServiceImpl;
import com.ydstadium.vo.BookingVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Api(tags = "预约管理")
@RestController
@RequestMapping("/api/booking")
public class BookingController {

    @Autowired
    private BookingService bookingService;
    @Autowired
    private MemberService memberService;
    @Autowired
    private CourseService courseService;

    @ApiOperation("分页查询")
    @GetMapping("/page")
    public Result<Page<BookingVO>> page(@RequestParam(defaultValue = "1") Integer current,
                                        @RequestParam(defaultValue = "10") Integer size,
                                        @RequestParam(required = false) Long memberId) {
        LambdaQueryWrapper<Booking> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(memberId != null, Booking::getMemberId, memberId);
        wrapper.orderByDesc(Booking::getCreateTime);
        Page<Booking> bookingPage = bookingService.page(new Page<>(current, size), wrapper);

        Map<Long, String> memberMap = memberService.list().stream().collect(Collectors.toMap(Member::getId, Member::getName, (a, b) -> a));
        Map<Long, String> courseMap = courseService.list().stream().collect(Collectors.toMap(Course::getId, Course::getName, (a, b) -> a));

        Page<BookingVO> voPage = new Page<>(bookingPage.getCurrent(), bookingPage.getSize(), bookingPage.getTotal());
        List<BookingVO> voList = bookingPage.getRecords().stream().map(b -> {
            BookingVO vo = new BookingVO();
            vo.setId(b.getId());
            vo.setMemberId(b.getMemberId());
            vo.setCourseId(b.getCourseId());
            vo.setBookingDate(b.getBookingDate());
            vo.setTimeSlot(b.getTimeSlot());
            vo.setStatus(b.getStatus());
            vo.setRemark(b.getRemark());
            vo.setCreateTime(b.getCreateTime());
            vo.setUpdateTime(b.getUpdateTime());
            vo.setMemberName(memberMap.getOrDefault(b.getMemberId(), ""));
            vo.setCourseName(courseMap.getOrDefault(b.getCourseId(), ""));
            return vo;
        }).collect(Collectors.toList());
        voPage.setRecords(voList);
        return Result.success(voPage);
    }

    @ApiOperation("根据ID查询")
    @GetMapping("/{id}")
    public Result<Booking> getById(@PathVariable Long id) {
        return Result.success(bookingService.getById(id));
    }

    @ApiOperation("课程预约")
    @PostMapping("/book")
    public Result<Boolean> book(@RequestBody Booking booking) {
        boolean result = bookingService.save(booking);
        return Result.success(result);
    }

    @ApiOperation("取消预约")
    @PutMapping("/cancel/{id}")
    public Result<Boolean> cancel(@PathVariable Long id) {
        boolean result = ((BookingServiceImpl) bookingService).cancelBooking(id);
        return Result.success(result);
    }

    @ApiOperation("查询会员预约记录")
    @GetMapping("/member/{memberId}")
    public Result<List<Booking>> getByMemberId(@PathVariable Long memberId) {
        LambdaQueryWrapper<Booking> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Booking::getMemberId, memberId).orderByDesc(Booking::getCreateTime);
        return Result.success(bookingService.list(wrapper));
    }

    @ApiOperation("修改")
    @PutMapping
    public Result<Boolean> update(@RequestBody Booking booking) {
        return Result.success(bookingService.updateById(booking));
    }

    @ApiOperation("删除")
    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        return Result.success(bookingService.removeById(id));
    }
}
