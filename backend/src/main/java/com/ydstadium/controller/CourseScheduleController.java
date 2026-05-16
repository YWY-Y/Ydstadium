package com.ydstadium.controller;

import com.ydstadium.common.Result;
import com.ydstadium.entity.CourseSchedule;
import com.ydstadium.service.CourseScheduleService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Api(tags = "课程排课管理")
@RestController
@RequestMapping("/api/course-schedule")
public class CourseScheduleController {

    @Autowired
    private CourseScheduleService courseScheduleService;

    @ApiOperation("查询课程排课")
    @GetMapping("/course/{courseId}")
    public Result<List<Map<String, Object>>> getSchedules(@PathVariable Long courseId) {
        return Result.success(courseScheduleService.getSchedules(courseId));
    }

    @ApiOperation("添加排课")
    @PostMapping
    public Result<Boolean> add(@RequestBody CourseSchedule schedule) {
        return Result.success(courseScheduleService.save(schedule));
    }

    @ApiOperation("修改排课")
    @PutMapping
    public Result<Boolean> update(@RequestBody CourseSchedule schedule) {
        return Result.success(courseScheduleService.updateById(schedule));
    }

    @ApiOperation("删除排课")
    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        return Result.success(courseScheduleService.removeById(id));
    }
}