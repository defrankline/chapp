package tz.co.chapp.money.dto;

import lombok.Builder;
import lombok.Data;
import tz.co.chapp.money.enums.TransactionStatus;
import tz.co.chapp.money.enums.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class TransactionResponse {
    private Long id;
    private BigDecimal amount;
    private TransactionType type;
    private TransactionStatus status;
    private String description;
    private String reference;
    private LocalDateTime timestamp;
    private String direction; // IN or OUT
}

