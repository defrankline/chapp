package tz.co.chapp.money.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.Set;

@Data
@AllArgsConstructor
public class AuthResponse {
    private String token;
    private String fullName;
    private Set<String> roles;
    private Set<String> permissions;
}

