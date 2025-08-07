package tz.co.chapp.money.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class MerchantPaymentRequest {
    private Long merchantId;
    private BigDecimal amount;
    private String reason;
}
