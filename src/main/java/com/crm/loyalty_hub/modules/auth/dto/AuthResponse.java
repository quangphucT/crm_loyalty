package com.crm.loyalty_hub.modules.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AuthResponse {
    SignInResponse signInResponse;
    private String accessToken;
    private String refreshToken;
}
