package tz.co.chapp.money.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class TopupWebhookPayload {
    private String transactionId;
    private String phone;
    private BigDecimal amount;
    private String status; // "SUCCESS" | "FAILED"
    private String reference;
}

