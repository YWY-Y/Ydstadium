package com.ydstadium.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ydstadium.entity.Payment;
import com.ydstadium.mapper.PaymentMapper;
import com.ydstadium.service.PaymentService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

@Service
public class PaymentServiceImpl extends ServiceImpl<PaymentMapper, Payment> implements PaymentService {

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Payment createPayment(Long memberId, BigDecimal amount, Integer paymentType, Integer payMethod, Long businessId, String remark) {
        Payment payment = new Payment();
        payment.setMemberId(memberId);
        payment.setAmount(amount);
        payment.setPaymentType(paymentType);
        payment.setPayMethod(payMethod);
        payment.setRemark(remark);
        payment.setOrderNo(generateOrderNo());
        payment.setCreateTime(LocalDateTime.now());
        this.save(payment);
        return payment;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean completePayment(Long paymentId) {
        Payment payment = this.getById(paymentId);
        if (payment == null) {
            return false;
        }
        return this.updateById(payment);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean cancelPayment(Long paymentId) {
        Payment payment = this.getById(paymentId);
        if (payment == null) {
            return false;
        }
        return this.removeById(paymentId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean refundPayment(Long paymentId, String reason) {
        Payment payment = this.getById(paymentId);
        if (payment == null) {
            return false;
        }
        payment.setRemark(payment.getRemark() != null ? payment.getRemark() + " | 退款原因: " + reason : "退款原因: " + reason);
        payment.setPaymentType(3);
        return this.updateById(payment);
    }

    @Override
    public BigDecimal getMemberTotalAmount(Long memberId) {
        LambdaQueryWrapper<Payment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Payment::getMemberId, memberId);
        return this.list(wrapper).stream()
                .map(Payment::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Override
    public Map<String, Object> getIncomeStatistics(String startTime, String endTime) {
        LambdaQueryWrapper<Payment> wrapper = new LambdaQueryWrapper<>();
        wrapper.ge(Payment::getCreateTime, startTime)
               .le(Payment::getCreateTime, endTime);

        Map<String, Object> result = new HashMap<>();
        BigDecimal totalIncome = this.list(wrapper).stream()
                .map(Payment::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        long count = this.count(wrapper);
        result.put("totalIncome", totalIncome);
        result.put("orderCount", count);
        result.put("avgAmount", count > 0 ? totalIncome.divide(BigDecimal.valueOf(count), 2, BigDecimal.ROUND_HALF_UP) : BigDecimal.ZERO);
        return result;
    }

    @Override
    public String generateOrderNo() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
        String timestamp = LocalDateTime.now().format(formatter);
        Random random = new Random();
        int randomNum = 1000 + random.nextInt(9000);
        return "PAY" + timestamp + randomNum;
    }
}
