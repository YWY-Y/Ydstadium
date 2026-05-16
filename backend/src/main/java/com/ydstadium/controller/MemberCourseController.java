package com.ydstadium.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ydstadium.common.Result;
import com.ydstadium.entity.Coach;
import com.ydstadium.entity.Course;
import com.ydstadium.entity.Member;
import com.ydstadium.entity.MemberCourse;
import com.ydstadium.service.CoachService;
import com.ydstadium.service.CourseService;
import com.ydstadium.service.MemberCourseService;
import com.ydstadium.service.MemberService;
import com.ydstadium.vo.MemberCourseVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Api(tags = "会员课程管理")
@RestController
@RequestMapping("/api/member-course")
public class MemberCourseController {

    @Autowired
    private MemberCourseService memberCourseService;
    @Autowired
    private MemberService memberService;
    @Autowired
    private CourseService courseService;
    @Autowired
    private CoachService coachService;

    @ApiOperation("分页查询")
    @GetMapping("/page")
    public Result<Page<MemberCourseVO>> page(@RequestParam(defaultValue = "1") Integer page,
                                              @RequestParam(defaultValue = "10") Integer pageSize,
                                              @RequestParam(required = false) Long memberId,
                                              @RequestParam(required = false) Long courseId) {
        LambdaQueryWrapper<MemberCourse> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(memberId != null, MemberCourse::getMemberId, memberId);
        wrapper.eq(courseId != null, MemberCourse::getCourseId, courseId);
        wrapper.orderByAsc(MemberCourse::getId);
        Page<MemberCourse> mcPage = memberCourseService.page(new Page<>(page, pageSize), wrapper);

        Map<Long, String> memberMap = memberService.list().stream()
                .collect(Collectors.toMap(Member::getId, Member::getName, (a, b) -> a));
        Map<Long, Course> courseMap = courseService.list().stream()
                .collect(Collectors.toMap(Course::getId, c -> c, (a, b) -> a));
        Map<Long, String> coachMap = coachService.list().stream()
                .collect(Collectors.toMap(Coach::getId, Coach::getName, (a, b) -> a));

        Page<MemberCourseVO> voPage = new Page<>(mcPage.getCurrent(), mcPage.getSize(), mcPage.getTotal());
        List<MemberCourseVO> voList = mcPage.getRecords().stream().map(mc -> {
            MemberCourseVO vo = new MemberCourseVO();
            vo.setId(mc.getId());
            vo.setMemberId(mc.getMemberId());
            vo.setCourseId(mc.getCourseId());
            vo.setTotalHours(mc.getTotalHours());
            vo.setUsedHours(mc.getUsedHours());
            vo.setStatus(mc.getStatus());
            vo.setEnrollTime(mc.getEnrollTime());
            vo.setExpireTime(mc.getExpireTime());
            vo.setCreateTime(mc.getCreateTime());
            vo.setUpdateTime(mc.getUpdateTime());
            vo.setMemberName(memberMap.getOrDefault(mc.getMemberId(), ""));
            vo.setRemainingHours((mc.getTotalHours() == null ? 0 : mc.getTotalHours())
                    - (mc.getUsedHours() == null ? 0 : mc.getUsedHours()));

            Course course = courseMap.get(mc.getCourseId());
            if (course != null) {
                vo.setCourseName(course.getName());
                vo.setCoachName(coachMap.getOrDefault(course.getCoachId(), ""));
            }
            return vo;
        }).collect(Collectors.toList());
        voPage.setRecords(voList);
        return Result.success(voPage);
    }

    @ApiOperation("会员报课")
    @PostMapping("/enroll")
    public Result<Boolean> enroll(@RequestBody MemberCourse memberCourse) {
        try {
            return Result.success(memberCourseService.enroll(memberCourse));
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }
    }

    @ApiOperation("消课")
    @PutMapping("/consume/{id}")
    public Result<Boolean> consumeHour(@PathVariable Long id) {
        try {
            return Result.success(memberCourseService.consumeHour(id));
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }
    }

    @ApiOperation("修改课时")
    @PutMapping("/hours/{id}")
    public Result<Boolean> updateHours(@PathVariable Long id, @RequestBody Map<String, Integer> body) {
        try {
            return Result.success(memberCourseService.updateHours(id, body.get("totalHours"), body.get("usedHours")));
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }
    }

    @ApiOperation("查询会员课程")
    @GetMapping("/member/{memberId}")
    public Result<List<Map<String, Object>>> getMemberCourses(@PathVariable Long memberId) {
        return Result.success(memberCourseService.getMemberCourses(memberId));
    }

    @ApiOperation("删除")
    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        return Result.success(memberCourseService.removeById(id));
    }
}