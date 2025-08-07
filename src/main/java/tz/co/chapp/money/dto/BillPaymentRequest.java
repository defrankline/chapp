package tz.co.chapp.money.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class BillPaymentRequest {

    @NotBlank(message = "Provider code is required")
    private String providerCode;

    @NotBlank(message = "Account number is required")
    private String accountNumber;

    @NotNull(message = "Amount is required")
    @DecimalMin(value = "100", message = "Minimum bill amount is TZS 100")
    private BigDecimal amount;

    private String reference; // Optional: will be generated if null
}



