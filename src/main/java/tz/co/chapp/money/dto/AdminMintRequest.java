package tz.co.chapp.money.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class AdminMintRequest {
    private Long destinationWalletId;
    private BigDecimal amount;
    private String reason;
}
