package com.ydstadium.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ydstadium.common.Result;
import com.ydstadium.entity.Equipment;
import com.ydstadium.service.EquipmentService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Api(tags = "器材管理")
@RestController
@RequestMapping("/api/equipment")
public class EquipmentController {

    @Autowired
    private EquipmentService equipmentService;

    @ApiOperation("分页查询")
    @GetMapping("/page")
    public Result<Page<Equipment>> page(@RequestParam(defaultValue = "1") Integer current,
                                        @RequestParam(defaultValue = "10") Integer size,
                                        @RequestParam(required = false) String name) {
        LambdaQueryWrapper<Equipment> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(name != null, Equipment::getName, name);
        wrapper.orderByDesc(Equipment::getCreateTime);
        return Result.success(equipmentService.page(new Page<>(current, size), wrapper));
    }

    @ApiOperation("根据ID查询")
    @GetMapping("/{id}")
    public Result<Equipment> getById(@PathVariable Long id) {
        return Result.success(equipmentService.getById(id));
    }

    @ApiOperation("新增")
    @PostMapping
    public Result<Boolean> save(@RequestBody Equipment equipment) {
        return Result.success(equipmentService.save(equipment));
    }

    @ApiOperation("修改")
    @PutMapping
    public Result<Boolean> update(@RequestBody Equipment equipment) {
        return Result.success(equipmentService.updateById(equipment));
    }

    @ApiOperation("删除")
    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        return Result.success(equipmentService.removeById(id));
    }
}
