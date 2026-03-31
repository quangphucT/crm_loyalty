package com.crm.loyalty_hub.modules.auth.dto;

import lombok.Data;

@Data
public class LogoutRequest {
    String refreshToken;
}
