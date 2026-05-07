package com.ydstadium.vo;

import com.ydstadium.entity.Payment;
import lombok.Data;

@Data
public class PaymentVO extends Payment {
    private String memberName;
}
