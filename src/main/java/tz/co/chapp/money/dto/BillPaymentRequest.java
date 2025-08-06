package tz.co.chapp.money.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class BillPaymentRequest {
    private BigDecimal amount;
    private String billerCode; // e.g., LUKU1234
    private String accountNumber; // e.g., meter/account
}

