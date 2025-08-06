package tz.co.chapp.money.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class TopupRequest {
    @NotBlank
    private String phone; // M-Pesa phone number

    @DecimalMin(value = "1.0", message = "Minimum topup is 1 TZS")
    private BigDecimal amount;
}

