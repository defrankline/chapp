package tz.co.chapp.money.dto;


import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class BillVerificationResponse {
    private String accountNumber;
    private String customerName;
    private BigDecimal amountDue;
    private String reference;
    private String providerCode;
    private String providerName;
}


