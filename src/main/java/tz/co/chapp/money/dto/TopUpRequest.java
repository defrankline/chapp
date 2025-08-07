package tz.co.chapp.money.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class TopUpRequest {
    private String phone;
    private BigDecimal amount;
}

