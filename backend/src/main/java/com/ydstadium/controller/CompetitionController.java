package com.ydstadium.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ydstadium.common.Result;
import com.ydstadium.entity.Competition;
import com.ydstadium.entity.Venue;
import com.ydstadium.service.CompetitionService;
import com.ydstadium.service.VenueService;
import com.ydstadium.vo.CompetitionVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Api(tags = "比赛活动管理")
@RestController
@RequestMapping("/api/competition")
public class CompetitionController {

    @Autowired
    private CompetitionService competitionService;
    @Autowired
    private VenueService venueService;

    @ApiOperation("分页查询")
    @GetMapping("/page")
    public Result<Page<CompetitionVO>> page(@RequestParam(defaultValue = "1") Integer current,
                                            @RequestParam(defaultValue = "10") Integer size,
                                            @RequestParam(required = false) String name) {
        LambdaQueryWrapper<Competition> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(name != null, Competition::getName, name);
        wrapper.orderByDesc(Competition::getCreateTime);
        Page<Competition> compPage = competitionService.page(new Page<>(current, size), wrapper);

        Map<Long, String> venueMap = venueService.list().stream().collect(Collectors.toMap(Venue::getId, Venue::getName, (a, b) -> a));

        Page<CompetitionVO> voPage = new Page<>(compPage.getCurrent(), compPage.getSize(), compPage.getTotal());
        List<CompetitionVO> voList = compPage.getRecords().stream().map(c -> {
            CompetitionVO vo = new CompetitionVO();
            vo.setId(c.getId());
            vo.setName(c.getName());
            vo.setVenueId(c.getVenueId());
            vo.setStartTime(c.getStartTime());
            vo.setEndTime(c.getEndTime());
            vo.setMaxParticipants(c.getMaxParticipants());
            vo.setDescription(c.getDescription());
            vo.setStatus(c.getStatus());
            vo.setCreateTime(c.getCreateTime());
            vo.setUpdateTime(c.getUpdateTime());
            vo.setVenueName(c.getVenueId() != null ? venueMap.getOrDefault(c.getVenueId(), "") : "");
            return vo;
        }).collect(Collectors.toList());
        voPage.setRecords(voList);
        return Result.success(voPage);
    }

    @ApiOperation("根据ID查询")
    @GetMapping("/{id}")
    public Result<Competition> getById(@PathVariable Long id) {
        return Result.success(competitionService.getById(id));
    }

    @ApiOperation("新增")
    @PostMapping
    public Result<Boolean> save(@RequestBody Competition competition) {
        return Result.success(competitionService.save(competition));
    }

    @ApiOperation("修改")
    @PutMapping
    public Result<Boolean> update(@RequestBody Competition competition) {
        return Result.success(competitionService.updateById(competition));
    }

    @ApiOperation("删除")
    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        return Result.success(competitionService.removeById(id));
    }
}
