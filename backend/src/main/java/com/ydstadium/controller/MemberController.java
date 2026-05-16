package com.ydstadium.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ydstadium.common.JwtUtils;
import com.ydstadium.common.Result;
import com.ydstadium.entity.Coach;
import com.ydstadium.entity.Member;
import com.ydstadium.service.CoachService;
import com.ydstadium.service.MemberService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Api(tags = "会员管理")
@RestController
@RequestMapping("/api/member")
public class MemberController {

    @Autowired
    private MemberService memberService;

    @Autowired
    private CoachService coachService;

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

        String token = JwtUtils.generateToken(member.getId(), member.getName());

        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("userInfo", member);
        result.put("role", member.getRole() != null ? member.getRole() : "user");

        if ("coach".equals(member.getRole())) {
            LambdaQueryWrapper<Coach> coachWrapper = new LambdaQueryWrapper<>();
            coachWrapper.eq(Coach::getPhone, member.getPhone());
            Coach coach = coachService.getOne(coachWrapper);
            if (coach != null) {
                result.put("coachId", coach.getId());
            }
        }

        return Result.success(result);
    }

    @ApiOperation("分页查询")
    @GetMapping("/page")
    public Result<Page<Member>> page(@RequestParam(defaultValue = "1") Integer page,
                                     @RequestParam(defaultValue = "10") Integer pageSize,
                                     @RequestParam(required = false) String name) {
        LambdaQueryWrapper<Member> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(name != null, Member::getName, name);
        wrapper.orderByAsc(Member::getId);
        return Result.success(memberService.page(new Page<>(page, pageSize), wrapper));
    }

    @ApiOperation("根据ID查询")
    @GetMapping("/{id}")
    public Result<Member> getById(@PathVariable Long id) {
        return Result.success(memberService.getById(id));
    }

    @ApiOperation("查询会员课程")
    @GetMapping("/courses/{memberId}")
    public Result<List<Map<String, Object>>> getMemberCourses(@PathVariable Long memberId) {
        return Result.success(memberService.getMemberCourses(memberId));
    }

    @ApiOperation("新增")
    @PostMapping
    public Result<Boolean> save(@RequestBody Member member) {
        member.setRole("user");
        return Result.success(memberService.save(member));
    }

    @ApiOperation("修改")
    @PutMapping
    public Result<Boolean> update(@RequestBody Member member) {
        return Result.success(memberService.updateById(member));
    }

    @ApiOperation("上传头像")
    @PostMapping("/avatar")
    public Result<Map<String, String>> uploadAvatar(@RequestParam("file") MultipartFile file,
                                                     @RequestParam("memberId") Long memberId) {
        if (file.isEmpty()) {
            return Result.error("请选择文件");
        }

        String originalFilename = file.getOriginalFilename();
        String ext = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            ext = originalFilename.substring(originalFilename.lastIndexOf("."));
        }

        String filename = "avatar_" + memberId + "_" + UUID.randomUUID().toString().substring(0, 8) + ext;

        File uploadDir = new File("./uploads/avatars/");
        if (!uploadDir.exists()) {
            uploadDir.mkdirs();
        }

        try {
            File dest = new File(uploadDir, filename);
            file.transferTo(dest);
        } catch (IOException e) {
            return Result.error("文件保存失败");
        }

        String avatarUrl = "/uploads/avatars/" + filename;

        Member member = memberService.getById(memberId);
        if (member == null) {
            return Result.error("会员不存在");
        }
        member.setAvatar(avatarUrl);
        memberService.updateById(member);

        Map<String, String> result = new HashMap<>();
        result.put("avatar", avatarUrl);
        return Result.success(result);
    }

    @ApiOperation("删除")
    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        return Result.success(memberService.removeById(id));
    }
}
