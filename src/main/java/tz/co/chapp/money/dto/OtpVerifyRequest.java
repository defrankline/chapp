package tz.co.chapp.money.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class OtpVerifyRequest {
    @NotBlank private String phone;
    @NotBlank private String code;
}

