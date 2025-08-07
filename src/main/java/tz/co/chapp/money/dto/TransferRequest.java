package tz.co.chapp.money.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class TransferRequest {
    private Long destinationWalletId;
    private BigDecimal amount;
    private String reason;
}
