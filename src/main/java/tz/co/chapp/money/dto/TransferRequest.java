package tz.co.chapp.money.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class TransferRequest {
    @NotNull
    private Long toUserId;

    @NotNull
    private BigDecimal amount;

    private String reason;
}
