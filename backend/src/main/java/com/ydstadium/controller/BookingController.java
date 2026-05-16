package com.ydstadium.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ydstadium.common.Result;
import com.ydstadium.entity.Booking;
import com.ydstadium.entity.Coach;
import com.ydstadium.entity.Course;
import com.ydstadium.entity.Member;
import com.ydstadium.entity.Venue;
import com.ydstadium.service.BookingService;
import com.ydstadium.service.CoachService;
import com.ydstadium.service.CourseService;
import com.ydstadium.service.MemberService;
import com.ydstadium.service.VenueService;
import com.ydstadium.vo.BookingVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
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
    @Autowired
    private CoachService coachService;
    @Autowired
    private VenueService venueService;

    @ApiOperation("分页查询")
    @GetMapping("/page")
    public Result<Page<BookingVO>> page(@RequestParam(defaultValue = "1") Integer page,
                                        @RequestParam(defaultValue = "10") Integer pageSize,
                                        @RequestParam(required = false) Long memberId,
                                        @RequestParam(required = false) Long coachId) {
        LambdaQueryWrapper<Booking> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(memberId != null, Booking::getMemberId, memberId);

        if (coachId != null) {
            LambdaQueryWrapper<Course> courseWrapper = new LambdaQueryWrapper<>();
            courseWrapper.eq(Course::getCoachId, coachId);
            List<Long> courseIds = courseService.list(courseWrapper).stream().map(Course::getId).collect(Collectors.toList());
            if (courseIds.isEmpty()) {
                Page<BookingVO> emptyPage = new Page<>(page, pageSize, 0);
                emptyPage.setRecords(java.util.Collections.emptyList());
                return Result.success(emptyPage);
            }
            wrapper.in(Booking::getCourseId, courseIds);
        }

        wrapper.orderByAsc(Booking::getId);
        Page<Booking> bookingPage = bookingService.page(new Page<>(page, pageSize), wrapper);

        Map<Long, String> memberMap = memberService.list().stream().collect(Collectors.toMap(Member::getId, Member::getName, (a, b) -> a));
        Map<Long, Course> courseMap = courseService.list().stream().collect(Collectors.toMap(Course::getId, c -> c, (a, b) -> a));
        Map<Long, String> coachMap = coachService.list().stream().collect(Collectors.toMap(Coach::getId, Coach::getName, (a, b) -> a));
        Map<Long, String> venueMap = venueService.list().stream().collect(Collectors.toMap(Venue::getId, Venue::getName, (a, b) -> a));

        Page<BookingVO> voPage = new Page<>(bookingPage.getCurrent(), bookingPage.getSize(), bookingPage.getTotal());
        List<BookingVO> voList = bookingPage.getRecords().stream().map(b -> {
            BookingVO vo = new BookingVO();
            vo.setId(b.getId());
            vo.setMemberId(b.getMemberId());
            vo.setCourseId(b.getCourseId());
            vo.setVenueId(b.getVenueId());
            vo.setBookingDate(b.getBookingDate());
            vo.setTimeSlot(b.getTimeSlot());
            vo.setStatus(b.getStatus());
            vo.setRemark(b.getRemark());
            vo.setCreateTime(b.getCreateTime());
            vo.setUpdateTime(b.getUpdateTime());
            vo.setMemberName(memberMap.getOrDefault(b.getMemberId(), ""));
            vo.setVenueName(venueMap.getOrDefault(b.getVenueId(), ""));

            Course course = courseMap.get(b.getCourseId());
            if (course != null) {
                vo.setCourseName(course.getName());
                vo.setCoachName(coachMap.getOrDefault(course.getCoachId(), ""));
            }
            return vo;
        }).collect(Collectors.toList());
        voPage.setRecords(voList);
        return Result.success(voPage);
    }

    @ApiOperation("根据ID查询")
    @GetMapping("/{id}")
    public Result<BookingVO> getById(@PathVariable Long id) {
        Booking b = bookingService.getById(id);
        if (b == null) {
            return Result.error("预约记录不存在");
        }
        BookingVO vo = buildVO(b);
        return Result.success(vo);
    }

    @ApiOperation("课程预约")
    @PostMapping("/book")
    public Result<Boolean> book(@RequestBody Booking booking) {
        try {
            boolean result = bookingService.book(booking);
            return Result.success(result);
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }
    }

    @ApiOperation("取消预约")
    @PutMapping("/cancel/{id}")
    public Result<Boolean> cancel(@PathVariable Long id) {
        try {
            boolean result = bookingService.cancelBooking(id);
            return Result.success(result);
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }
    }

    @ApiOperation("消课")
    @PutMapping("/consume/{id}")
    public Result<Boolean> consumeHour(@PathVariable Long id) {
        try {
            return Result.success(bookingService.consumeHour(id));
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }
    }

    @ApiOperation("修改课时")
    @PutMapping("/hours/{id}")
    public Result<Boolean> updateHours(@PathVariable Long id, @RequestBody Map<String, Integer> body) {
        try {
            return Result.success(bookingService.updateHours(id, body.get("totalHours"), body.get("usedHours")));
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }
    }

    @ApiOperation("查询会员预约记录")
    @GetMapping("/member/{memberId}")
    public Result<List<BookingVO>> getByMemberId(@PathVariable Long memberId) {
        LambdaQueryWrapper<Booking> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Booking::getMemberId, memberId).orderByAsc(Booking::getId);
        List<BookingVO> voList = bookingService.list(wrapper).stream().map(this::buildVO).collect(Collectors.toList());
        return Result.success(voList);
    }

    @ApiOperation("检查场地空闲状态")
    @GetMapping("/checkVenue")
    public Result<Integer> checkVenue(@RequestParam Long venueId,
                                      @RequestParam String date,
                                      @RequestParam String timeSlot) {
        Integer status = bookingService.checkVenueAvailable(venueId, LocalDate.parse(date), timeSlot);
        return Result.success(status);
    }

    @ApiOperation("获取所有可用场地")
    @GetMapping("/availableVenues")
    public Result<List<Venue>> availableVenues(@RequestParam String date,
                                               @RequestParam String timeSlot) {
        List<Venue> allVenues = venueService.list(new LambdaQueryWrapper<Venue>().eq(Venue::getStatus, 1));
        List<Venue> available = allVenues.stream()
                .filter(v -> bookingService.checkVenueAvailable(v.getId(), LocalDate.parse(date), timeSlot) == 1)
                .collect(Collectors.toList());
        return Result.success(available);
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

    private BookingVO buildVO(Booking b) {
        BookingVO vo = new BookingVO();
        vo.setId(b.getId());
        vo.setMemberId(b.getMemberId());
        vo.setCourseId(b.getCourseId());
        vo.setVenueId(b.getVenueId());
        vo.setBookingDate(b.getBookingDate());
        vo.setTimeSlot(b.getTimeSlot());
        vo.setStatus(b.getStatus());
        vo.setRemark(b.getRemark());
        vo.setCreateTime(b.getCreateTime());
        vo.setUpdateTime(b.getUpdateTime());

        Member member = memberService.getById(b.getMemberId());
        if (member != null) {
            vo.setMemberName(member.getName());
        }

        Course course = courseService.getById(b.getCourseId());
        if (course != null) {
            vo.setCourseName(course.getName());
            Coach coach = coachService.getById(course.getCoachId());
            if (coach != null) {
                vo.setCoachName(coach.getName());
            }
        }

        Venue venue = venueService.getById(b.getVenueId());
        if (venue != null) {
            vo.setVenueName(venue.getName());
        }

        return vo;
    }
}
