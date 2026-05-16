package com.ydstadium.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ydstadium.common.Result;
import com.ydstadium.entity.Course;
import com.ydstadium.entity.Coach;
import com.ydstadium.service.CourseService;
import com.ydstadium.service.CoachService;
import com.ydstadium.vo.CourseVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Api(tags = "课程管理")
@RestController
@RequestMapping("/api/course")
public class CourseController {

    @Autowired
    private CourseService courseService;
    @Autowired
    private CoachService coachService;

    @ApiOperation("分页查询")
    @GetMapping("/page")
    public Result<Page<CourseVO>> page(@RequestParam(defaultValue = "1") Integer page,
                                       @RequestParam(defaultValue = "10") Integer pageSize,
                                       @RequestParam(required = false) String name,
                                       @RequestParam(required = false) Long coachId) {
        LambdaQueryWrapper<Course> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(name != null, Course::getName, name);
        wrapper.eq(coachId != null, Course::getCoachId, coachId);
        wrapper.orderByAsc(Course::getId);
        Page<Course> coursePage = courseService.page(new Page<>(page, pageSize), wrapper);

        List<Coach> coaches = coachService.list();
        Map<Long, String> coachMap = coaches.stream().collect(Collectors.toMap(Coach::getId, Coach::getName, (a, b) -> a));

        Page<CourseVO> voPage = new Page<>(coursePage.getCurrent(), coursePage.getSize(), coursePage.getTotal());
        List<CourseVO> voList = coursePage.getRecords().stream().map(c -> {
            CourseVO vo = new CourseVO();
            vo.setId(c.getId());
            vo.setName(c.getName());
            vo.setCoachId(c.getCoachId());
            vo.setCourseType(c.getCourseType());
            vo.setMaxStudents(c.getMaxStudents());
            vo.setDuration(c.getDuration());
            vo.setPrice(c.getPrice());
            vo.setDescription(c.getDescription());
            vo.setStatus(c.getStatus());
            vo.setCreateTime(c.getCreateTime());
            vo.setUpdateTime(c.getUpdateTime());
            vo.setCoachName(coachMap.getOrDefault(c.getCoachId(), ""));
            return vo;
        }).collect(Collectors.toList());
        voPage.setRecords(voList);
        return Result.success(voPage);
    }

    @ApiOperation("根据ID查询")
    @GetMapping("/{id}")
    public Result<Course> getById(@PathVariable Long id) {
        return Result.success(courseService.getById(id));
    }

    @ApiOperation("新增")
    @PostMapping
    public Result<Boolean> save(@RequestBody Course course) {
        return Result.success(courseService.save(course));
    }

    @ApiOperation("修改")
    @PutMapping
    public Result<Boolean> update(@RequestBody Course course) {
        return Result.success(courseService.updateById(course));
    }

    @ApiOperation("删除")
    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        return Result.success(courseService.removeById(id));
    }
}
