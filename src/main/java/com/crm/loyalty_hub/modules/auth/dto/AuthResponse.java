package com.crm.loyalty_hub.modules.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.UUID;

@Data
@AllArgsConstructor
public class AuthResponse {
    SignInResponse signInResponse;
    private String accessToken;
    private String refreshToken;
    private UUID deviceId;
}
