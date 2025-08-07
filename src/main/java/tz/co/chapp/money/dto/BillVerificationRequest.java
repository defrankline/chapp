package tz.co.chapp.money.dto;

import lombok.Data;

@Data
public class BillVerificationRequest {
    private String providerCode;
    private String accountNumber;
}

