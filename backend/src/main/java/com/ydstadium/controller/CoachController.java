package com.ydstadium.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ydstadium.common.Result;
import com.ydstadium.entity.Coach;
import com.ydstadium.entity.Member;
import com.ydstadium.service.CoachService;
import com.ydstadium.service.MemberService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@Api(tags = "教练管理")
@RestController
@RequestMapping("/api/coach")
public class CoachController {

    @Autowired
    private CoachService coachService;

    @Autowired
    private MemberService memberService;

    @ApiOperation("分页查询")
    @GetMapping("/page")
    public Result<Page<Coach>> page(@RequestParam(defaultValue = "1") Integer page,
                                    @RequestParam(defaultValue = "10") Integer pageSize,
                                    @RequestParam(required = false) String name) {
        LambdaQueryWrapper<Coach> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(name != null, Coach::getName, name);
        wrapper.orderByAsc(Coach::getId);
        return Result.success(coachService.page(new Page<>(page, pageSize), wrapper));
    }

    @ApiOperation("根据ID查询")
    @GetMapping("/{id}")
    public Result<Coach> getById(@PathVariable Long id) {
        return Result.success(coachService.getById(id));
    }

    @ApiOperation("新增")
    @PostMapping
    public Result<Map<String, Object>> save(@RequestBody Map<String, Object> coachForm) {
        Coach coach = new Coach();
        coach.setName((String) coachForm.get("name"));
        coach.setPhone((String) coachForm.get("phone"));
        coach.setGender(coachForm.get("gender") != null ? ((Number) coachForm.get("gender")).intValue() : 1);
        coach.setSpecialty((String) coachForm.get("specialty"));
        coach.setLevel(coachForm.get("level") != null ? ((Number) coachForm.get("level")).intValue() : 1);
        Object salary = coachForm.get("salary");
        coach.setSalary(salary != null ? new java.math.BigDecimal(salary.toString()) : null);
        coach.setStatus(coachForm.get("status") != null ? ((Number) coachForm.get("status")).intValue() : 1);

        String password = (String) coachForm.get("password");

        coachService.save(coach);

        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("coachId", coach.getId());

        if (password != null && !password.isEmpty() && coach.getPhone() != null && !coach.getPhone().isEmpty()) {
            Member member = createOrUpdateCoachMember(coach, password);
            coach.setUserId(member.getId());
            coachService.updateById(coach);
            result.put("accountCreated", true);
            result.put("memberId", member.getId());
        }

        return Result.success(result);
    }

    @ApiOperation("修改")
    @PutMapping
    public Result<Map<String, Object>> update(@RequestBody Map<String, Object> coachForm) {
        Coach coach = new Coach();
        coach.setId(coachForm.get("id") != null ? ((Number) coachForm.get("id")).longValue() : null);
        coach.setName((String) coachForm.get("name"));
        coach.setPhone((String) coachForm.get("phone"));
        coach.setGender(coachForm.get("gender") != null ? ((Number) coachForm.get("gender")).intValue() : 1);
        coach.setSpecialty((String) coachForm.get("specialty"));
        coach.setLevel(coachForm.get("level") != null ? ((Number) coachForm.get("level")).intValue() : 1);
        Object salary = coachForm.get("salary");
        coach.setSalary(salary != null ? new java.math.BigDecimal(salary.toString()) : null);
        coach.setStatus(coachForm.get("status") != null ? ((Number) coachForm.get("status")).intValue() : 1);

        String password = (String) coachForm.get("password");

        coachService.updateById(coach);

        Map<String, Object> result = new HashMap<>();
        result.put("success", true);

        if (password != null && !password.isEmpty() && coach.getPhone() != null && !coach.getPhone().isEmpty()) {
            Member member = createOrUpdateCoachMember(coach, password);
            coach.setUserId(member.getId());
            coachService.updateById(coach);
            result.put("accountSynced", true);
        }

        return Result.success(result);
    }

    @ApiOperation("为教练设置登录账号")
    @PostMapping("/{id}/set-account")
    public Result<Map<String, Object>> setAccount(@PathVariable Long id, @RequestBody Map<String, String> body) {
        Coach coach = coachService.getById(id);
        if (coach == null) {
            return Result.error("教练不存在");
        }

        String password = body.get("password");
        if (password == null || password.isEmpty()) {
            return Result.error("密码不能为空");
        }
        if (coach.getPhone() == null || coach.getPhone().isEmpty()) {
            return Result.error("教练手机号为空，请先完善手机号");
        }

        Member member = createOrUpdateCoachMember(coach, password);
        coach.setUserId(member.getId());
        coachService.updateById(coach);

        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("memberId", member.getId());
        result.put("message", "账号设置成功，可使用手机号 " + coach.getPhone() + " 登录");
        return Result.success(result);
    }

    @ApiOperation("删除")
    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        return Result.success(coachService.removeById(id));
    }

    private Member createOrUpdateCoachMember(Coach coach, String password) {
        LambdaQueryWrapper<Member> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Member::getPhone, coach.getPhone());
        Member member = memberService.getOne(wrapper);

        if (member == null) {
            member = new Member();
            member.setName(coach.getName());
            member.setPhone(coach.getPhone());
            member.setPassword(password);
            member.setRole("coach");
            member.setGender(coach.getGender());
            memberService.save(member);
        } else {
            member.setPassword(password);
            member.setRole("coach");
            if (member.getName() == null || member.getName().isEmpty()) {
                member.setName(coach.getName());
            }
            memberService.updateById(member);
        }

        return member;
    }
}