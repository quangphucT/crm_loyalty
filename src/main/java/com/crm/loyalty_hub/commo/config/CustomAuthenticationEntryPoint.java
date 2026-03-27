package com.crm.loyalty_hub.commo.config;

import com.crm.loyalty_hub.commo.exception.TokenExpiredException;
import com.crm.loyalty_hub.commo.exception.TokenInValidException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

@Component
public class CustomAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                         AuthenticationException authException) throws IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", 401);

        Throwable cause = authException;
        if (authException instanceof TokenExpiredException) {
            body.put("error", "Token expired");
            body.put("message", authException.getMessage());
        } else if (authException instanceof TokenInValidException) {
            body.put("error", "Invalid token");
            body.put("message", authException.getMessage());
        } else if (authException.getCause() instanceof TokenExpiredException) {
            TokenExpiredException e = (TokenExpiredException) authException.getCause();
            body.put("error", "Token expired");
            body.put("message", e.getMessage());
        } else if (authException.getCause() instanceof TokenInValidException) {
            TokenInValidException e = (TokenInValidException) authException.getCause();
            body.put("error", "Invalid token");
            body.put("message", e.getMessage());
        } else {
            body.put("error", "Unauthorized");
            body.put("message", authException.getMessage());
        }

        mapper.writeValue(response.getWriter(), body);
    }
}