package tz.co.chapp.money.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class TopupWebhookPayload {
    private String phone;
    private BigDecimal amount;
    private String status;      // e.g. "SUCCESS"
    private String reference;   // e.g. M-Pesa Txn ID (e.g. "NXX8VC9X0G")
}


