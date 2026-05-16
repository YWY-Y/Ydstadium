package com.ydstadium.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ydstadium.common.Result;
import com.ydstadium.entity.Coach;
import com.ydstadium.entity.Course;
import com.ydstadium.entity.TrialBooking;
import com.ydstadium.entity.Venue;
import com.ydstadium.service.CoachService;
import com.ydstadium.service.CourseService;
import com.ydstadium.service.TrialBookingService;
import com.ydstadium.service.VenueService;
import com.ydstadium.vo.TrialBookingVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Api(tags = "体验课管理")
@RestController
@RequestMapping("/api/trial")
public class TrialBookingController {

    @Autowired
    private TrialBookingService trialBookingService;
    @Autowired
    private CourseService courseService;
    @Autowired
    private CoachService coachService;
    @Autowired
    private VenueService venueService;

    @ApiOperation("分页查询")
    @GetMapping("/page")
    public Result<Page<TrialBookingVO>> page(@RequestParam(defaultValue = "1") Integer page,
                                             @RequestParam(defaultValue = "10") Integer pageSize,
                                             @RequestParam(required = false) String name) {
        LambdaQueryWrapper<TrialBooking> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(name != null, TrialBooking::getName, name);
        wrapper.orderByAsc(TrialBooking::getId);
        Page<TrialBooking> trialPage = trialBookingService.page(new Page<>(page, pageSize), wrapper);

        Map<Long, Course> courseMap = courseService.list().stream().collect(Collectors.toMap(Course::getId, c -> c, (a, b) -> a));
        Map<Long, String> coachMap = coachService.list().stream().collect(Collectors.toMap(Coach::getId, Coach::getName, (a, b) -> a));
        Map<Long, String> venueMap = venueService.list().stream().collect(Collectors.toMap(Venue::getId, Venue::getName, (a, b) -> a));

        Page<TrialBookingVO> voPage = new Page<>(trialPage.getCurrent(), trialPage.getSize(), trialPage.getTotal());
        List<TrialBookingVO> voList = trialPage.getRecords().stream().map(t -> {
            TrialBookingVO vo = new TrialBookingVO();
            vo.setId(t.getId());
            vo.setName(t.getName());
            vo.setPhone(t.getPhone());
            vo.setCourseId(t.getCourseId());
            vo.setVenueId(t.getVenueId());
            vo.setBookingDate(t.getBookingDate());
            vo.setTimeSlot(t.getTimeSlot());
            vo.setStatus(t.getStatus());
            vo.setRemark(t.getRemark());
            vo.setCreateTime(t.getCreateTime());
            vo.setUpdateTime(t.getUpdateTime());
            vo.setVenueName(venueMap.getOrDefault(t.getVenueId(), ""));

            Course course = courseMap.get(t.getCourseId());
            if (course != null) {
                vo.setCourseName(course.getName());
                vo.setCoachName(coachMap.getOrDefault(course.getCoachId(), ""));
            }
            return vo;
        }).collect(Collectors.toList());
        voPage.setRecords(voList);
        return Result.success(voPage);
    }

    @ApiOperation("新增体验课预约")
    @PostMapping("/book")
    public Result<Boolean> book(@RequestBody TrialBooking trialBooking) {
        try {
            return Result.success(trialBookingService.book(trialBooking));
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }
    }

    @ApiOperation("取消预约")
    @PutMapping("/cancel/{id}")
    public Result<Boolean> cancel(@PathVariable Long id) {
        try {
            return Result.success(trialBookingService.cancelBooking(id));
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }
    }

    @ApiOperation("检查场地空闲状态")
    @GetMapping("/checkVenue")
    public Result<Integer> checkVenue(@RequestParam Long venueId,
                                      @RequestParam String date,
                                      @RequestParam String timeSlot) {
        Integer status = trialBookingService.checkVenueAvailable(venueId, LocalDate.parse(date), timeSlot);
        return Result.success(status);
    }

    @ApiOperation("获取所有可用场地")
    @GetMapping("/availableVenues")
    public Result<List<Venue>> availableVenues(@RequestParam String date,
                                               @RequestParam String timeSlot) {
        List<Venue> all = venueService.list(new LambdaQueryWrapper<Venue>().eq(Venue::getStatus, 1));
        List<Venue> available = all.stream()
                .filter(v -> trialBookingService.checkVenueAvailable(v.getId(), LocalDate.parse(date), timeSlot) == 1)
                .collect(Collectors.toList());
        return Result.success(available);
    }

    @ApiOperation("修改")
    @PutMapping
    public Result<Boolean> update(@RequestBody TrialBooking trialBooking) {
        return Result.success(trialBookingService.updateById(trialBooking));
    }

    @ApiOperation("删除")
    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        return Result.success(trialBookingService.removeById(id));
    }
}
