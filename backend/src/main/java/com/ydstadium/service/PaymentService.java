package com.ydstadium.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ydstadium.entity.Payment;

import java.math.BigDecimal;
import java.util.Map;

public interface PaymentService extends IService<Payment> {

    /**
     * 创建支付订单
     */
    Payment createPayment(Long memberId, BigDecimal amount, Integer paymentType, Integer payMethod, Long businessId, String remark);

    /**
     * 完成支付
     */
    boolean completePayment(Long paymentId);

    /**
     * 取消支付
     */
    boolean cancelPayment(Long paymentId);

    /**
     * 退款
     */
    boolean refundPayment(Long paymentId, String reason);

    /**
     * 统计会员消费总额
     */
    BigDecimal getMemberTotalAmount(Long memberId);

    /**
     * 统计时间段内收入
     */
    Map<String, Object> getIncomeStatistics(String startTime, String endTime);

    /**
     * 生成唯一订单号
     */
    String generateOrderNo();
}
