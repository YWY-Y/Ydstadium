package com.ydstadium.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ydstadium.common.JwtUtils;
import com.ydstadium.common.Result;
import com.ydstadium.entity.Member;
import com.ydstadium.service.MemberService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@Api(tags = "会员管理")
@RestController
@RequestMapping("/api/member")
public class MemberController {

    @Autowired
    private MemberService memberService;

    @ApiOperation("登录")
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> loginForm) {
        String phone = loginForm.get("phone");
        String password = loginForm.get("password");
        String role = loginForm.get("role");

        if (phone == null || phone.isEmpty()) {
            return Result.error("手机号不能为空");
        }
        if (password == null || password.isEmpty()) {
            return Result.error("密码不能为空");
        }

        LambdaQueryWrapper<Member> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Member::getPhone, phone);
        Member member = memberService.getOne(wrapper);

        if (member == null) {
            return Result.error("用户不存在");
        }

        if (!member.getPassword().equals(password)) {
            return Result.error("密码错误");
        }

        if ("admin".equals(role)) {
            if (member.getMemberType() == null || member.getMemberType() != 3) {
                return Result.error("该账号不是管理员");
            }
        }

        String token = JwtUtils.generateToken(member.getId(), member.getName());

        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("userInfo", member);
        result.put("role", "admin".equals(role) ? "admin" : "user");
        return Result.success(result);
    }

    @ApiOperation("分页查询")
    @GetMapping("/page")
    public Result<Page<Member>> page(@RequestParam(defaultValue = "1") Integer current,
                                     @RequestParam(defaultValue = "10") Integer size,
                                     @RequestParam(required = false) String name) {
        LambdaQueryWrapper<Member> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(name != null, Member::getName, name);
        wrapper.orderByDesc(Member::getCreateTime);
        return Result.success(memberService.page(new Page<>(current, size), wrapper));
    }

    @ApiOperation("根据ID查询")
    @GetMapping("/{id}")
    public Result<Member> getById(@PathVariable Long id) {
        return Result.success(memberService.getById(id));
    }

    @ApiOperation("新增")
    @PostMapping
    public Result<Boolean> save(@RequestBody Member member) {
        return Result.success(memberService.save(member));
    }

    @ApiOperation("修改")
    @PutMapping
    public Result<Boolean> update(@RequestBody Member member) {
        return Result.success(memberService.updateById(member));
    }

    @ApiOperation("删除")
    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        return Result.success(memberService.removeById(id));
    }
}
