package tz.co.chapp.money.dto;

import lombok.Data;

@Data
public class AuthRequest {
    private String phone;
    private String pin;
}

