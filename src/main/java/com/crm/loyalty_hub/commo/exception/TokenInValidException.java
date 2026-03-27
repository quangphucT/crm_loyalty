package com.crm.loyalty_hub.commo.exception;

import org.springframework.security.core.AuthenticationException;

public class TokenInValidException extends AuthenticationException {
    public TokenInValidException(String message) {
        super(message);
    }
}
