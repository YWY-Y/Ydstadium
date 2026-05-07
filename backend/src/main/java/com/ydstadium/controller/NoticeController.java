package com.ydstadium.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ydstadium.common.Result;
import com.ydstadium.entity.Notice;
import com.ydstadium.service.NoticeService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Api(tags = "公告管理")
@RestController
@RequestMapping("/api/notice")
public class NoticeController {

    @Autowired
    private NoticeService noticeService;

    @ApiOperation("分页查询")
    @GetMapping("/page")
    public Result<Page<Notice>> page(@RequestParam(defaultValue = "1") Integer current,
                                     @RequestParam(defaultValue = "10") Integer size,
                                     @RequestParam(required = false) String title) {
        LambdaQueryWrapper<Notice> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(title != null, Notice::getTitle, title);
        wrapper.orderByDesc(Notice::getCreateTime);
        return Result.success(noticeService.page(new Page<>(current, size), wrapper));
    }

    @ApiOperation("根据ID查询")
    @GetMapping("/{id}")
    public Result<Notice> getById(@PathVariable Long id) {
        return Result.success(noticeService.getById(id));
    }

    @ApiOperation("新增")
    @PostMapping
    public Result<Boolean> save(@RequestBody Notice notice) {
        return Result.success(noticeService.save(notice));
    }

    @ApiOperation("修改")
    @PutMapping
    public Result<Boolean> update(@RequestBody Notice notice) {
        return Result.success(noticeService.updateById(notice));
    }

    @ApiOperation("删除")
    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        return Result.success(noticeService.removeById(id));
    }
}
