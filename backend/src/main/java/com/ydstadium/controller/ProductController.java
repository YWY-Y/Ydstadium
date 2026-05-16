package com.ydstadium.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ydstadium.common.Result;
import com.ydstadium.entity.Product;
import com.ydstadium.service.ProductService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Api(tags = "套餐产品管理")
@RestController
@RequestMapping("/api/product")
public class ProductController {

    @Autowired
    private ProductService productService;

    @ApiOperation("分页查询")
    @GetMapping("/page")
    public Result<Page<Product>> page(@RequestParam(defaultValue = "1") Integer page,
                                       @RequestParam(defaultValue = "10") Integer pageSize,
                                       @RequestParam(required = false) String name) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(name != null, Product::getName, name);
        wrapper.orderByAsc(Product::getId);
        return Result.success(productService.page(new Page<>(page, pageSize), wrapper));
    }

    @ApiOperation("查询上架产品")
    @GetMapping("/list")
    public Result<List<Product>> list() {
        return Result.success(productService.list(
                new LambdaQueryWrapper<Product>().eq(Product::getStatus, 1).orderByAsc(Product::getId)
        ));
    }

    @ApiOperation("根据ID查询")
    @GetMapping("/{id}")
    public Result<Product> getById(@PathVariable Long id) {
        return Result.success(productService.getById(id));
    }

    @ApiOperation("新增")
    @PostMapping
    public Result<Boolean> add(@RequestBody Product product) {
        return Result.success(productService.save(product));
    }

    @ApiOperation("修改")
    @PutMapping
    public Result<Boolean> update(@RequestBody Product product) {
        return Result.success(productService.updateById(product));
    }

    @ApiOperation("删除")
    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        return Result.success(productService.removeById(id));
    }
}