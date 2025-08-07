package tz.co.chapp.money.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class AdminFloatRequest {
    private Long agentWalletId;
    private BigDecimal amount;
    private String reason;
}
