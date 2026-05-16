package com.ydstadium.controller;

import com.ydstadium.common.Result;
import com.ydstadium.entity.CompetitionRegistration;
import com.ydstadium.service.CompetitionRegistrationService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Api(tags = "比赛报名管理")
@RestController
@RequestMapping("/api/competition-reg")
public class CompetitionRegistrationController {

    @Autowired
    private CompetitionRegistrationService registrationService;

    @ApiOperation("报名参赛")
    @PostMapping
    public Result<Boolean> register(@RequestBody CompetitionRegistration registration) {
        try {
            return Result.success(registrationService.register(registration));
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }
    }

    @ApiOperation("查询比赛报名列表")
    @GetMapping("/competition/{competitionId}")
    public Result<List<Map<String, Object>>> getRegistrations(@PathVariable Long competitionId) {
        return Result.success(registrationService.getRegistrations(competitionId));
    }

    @ApiOperation("取消报名")
    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        return Result.success(registrationService.removeById(id));
    }
}