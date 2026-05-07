package com.ydstadium.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ydstadium.common.Result;
import com.ydstadium.entity.Payment;
import com.ydstadium.entity.Member;
import com.ydstadium.service.PaymentService;
import com.ydstadium.service.MemberService;
import com.ydstadium.vo.PaymentVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Api(tags = "缴费管理")
@RestController
@RequestMapping("/api/payment")
public class PaymentController {

    @Autowired
    private PaymentService paymentService;
    @Autowired
    private MemberService memberService;

    @ApiOperation("分页查询")
    @GetMapping("/page")
    public Result<Page<PaymentVO>> page(@RequestParam(defaultValue = "1") Integer current,
                                        @RequestParam(defaultValue = "10") Integer size,
                                        @RequestParam(required = false) Long memberId,
                                        @RequestParam(required = false) Integer paymentType) {
        LambdaQueryWrapper<Payment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(memberId != null, Payment::getMemberId, memberId);
        wrapper.eq(paymentType != null, Payment::getPaymentType, paymentType);
        wrapper.orderByDesc(Payment::getCreateTime);
        Page<Payment> payPage = paymentService.page(new Page<>(current, size), wrapper);

        Map<Long, String> memberMap = memberService.list().stream().collect(Collectors.toMap(Member::getId, Member::getName, (a, b) -> a));

        Page<PaymentVO> voPage = new Page<>(payPage.getCurrent(), payPage.getSize(), payPage.getTotal());
        List<PaymentVO> voList = payPage.getRecords().stream().map(p -> {
            PaymentVO vo = new PaymentVO();
            vo.setId(p.getId());
            vo.setMemberId(p.getMemberId());
            vo.setAmount(p.getAmount());
            vo.setPaymentType(p.getPaymentType());
            vo.setPayMethod(p.getPayMethod());
            vo.setOrderNo(p.getOrderNo());
            vo.setRemark(p.getRemark());
            vo.setCreateTime(p.getCreateTime());
            vo.setMemberName(memberMap.getOrDefault(p.getMemberId(), ""));
            return vo;
        }).collect(Collectors.toList());
        voPage.setRecords(voList);
        return Result.success(voPage);
    }

    @ApiOperation("根据ID查询")
    @GetMapping("/{id}")
    public Result<Payment> getById(@PathVariable Long id) {
        return Result.success(paymentService.getById(id));
    }

    @ApiOperation("新增")
    @PostMapping
    public Result<Boolean> save(@RequestBody Payment payment) {
        return Result.success(paymentService.save(payment));
    }

    @ApiOperation("修改")
    @PutMapping
    public Result<Boolean> update(@RequestBody Payment payment) {
        return Result.success(paymentService.updateById(payment));
    }

    @ApiOperation("删除")
    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        return Result.success(paymentService.removeById(id));
    }
}
