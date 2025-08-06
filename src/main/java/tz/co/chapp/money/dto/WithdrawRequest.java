package tz.co.chapp.money.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class WithdrawRequest {

    @NotBlank
    private String phone;

    @DecimalMin(value = "1.0", message = "Minimum withdrawal is 1 TZS")
    private BigDecimal amount;

    private String reason;
}
