package com.ydstadium.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ydstadium.common.Result;
import com.ydstadium.entity.Venue;
import com.ydstadium.service.VenueService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Api(tags = "场馆管理")
@RestController
@RequestMapping("/api/venue")
public class VenueController {

    @Autowired
    private VenueService venueService;

    @ApiOperation("分页查询")
    @GetMapping("/page")
    public Result<Page<Venue>> page(@RequestParam(defaultValue = "1") Integer current,
                                    @RequestParam(defaultValue = "10") Integer size,
                                    @RequestParam(required = false) String name) {
        LambdaQueryWrapper<Venue> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(name != null, Venue::getName, name);
        wrapper.orderByDesc(Venue::getCreateTime);
        return Result.success(venueService.page(new Page<>(current, size), wrapper));
    }

    @ApiOperation("根据ID查询")
    @GetMapping("/{id}")
    public Result<Venue> getById(@PathVariable Long id) {
        return Result.success(venueService.getById(id));
    }

    @ApiOperation("新增")
    @PostMapping
    public Result<Boolean> save(@RequestBody Venue venue) {
        return Result.success(venueService.save(venue));
    }

    @ApiOperation("修改")
    @PutMapping
    public Result<Boolean> update(@RequestBody Venue venue) {
        return Result.success(venueService.updateById(venue));
    }

    @ApiOperation("删除")
    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        return Result.success(venueService.removeById(id));
    }
}
