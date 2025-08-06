package tz.co.chapp.money.dto;

import jakarta.validation.constraints.DecimalMin;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class RedeemRequest {
    @DecimalMin(value = "1.0", message = "Minimum redeem is 1 point")
    private BigDecimal points;

    private String reason;
}

