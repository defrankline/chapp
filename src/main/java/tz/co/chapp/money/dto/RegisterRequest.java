package tz.co.chapp.money.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class RegisterRequest {
    @NotBlank
    private String phone;

    @NotBlank
    private String fullName;

    @NotBlank
    private String pin;

    @NotBlank
    private String nationalId;

    private String referralCode; // ✅ Optional

    private boolean isAgent;

}

