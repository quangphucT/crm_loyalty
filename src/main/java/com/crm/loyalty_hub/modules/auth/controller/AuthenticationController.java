package com.crm.loyalty_hub.modules.auth.controller;
import com.crm.loyalty_hub.commo.validation.sequence.AuthValidationOrder;
import com.crm.loyalty_hub.modules.auth.dto.AuthResponse;
import com.crm.loyalty_hub.modules.auth.dto.LoginRequest;
import com.crm.loyalty_hub.modules.auth.dto.RegisterRequest;
import com.crm.loyalty_hub.modules.auth.service.AuthenticationService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import java.util.LinkedHashMap;
import java.util.Map;
@CrossOrigin("*")
@RestController
@RequestMapping("/api/auth/")
public class AuthenticationController {
    @Autowired
    AuthenticationService authenticationService;
    @PostMapping("register")
    public ResponseEntity register(@Validated(AuthValidationOrder.class) @RequestBody RegisterRequest registerRequest) {
        authenticationService.register(registerRequest);
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("message","Register Successfully");
        return ResponseEntity.ok(response);
    }
    @PostMapping("login")
    public ResponseEntity login(@Validated(AuthValidationOrder.class) @RequestBody LoginRequest loginRequest, HttpServletResponse httpResponse){
        AuthResponse authResponse = authenticationService.login(loginRequest);

        ResponseCookie accessCookie = ResponseCookie
                .from("accessToken", authResponse.getAccessToken())
                .httpOnly(true)
                .secure(true)
                .path("/")
                .maxAge(60*5)
                .sameSite("Strict")
                .build();

        httpResponse.addHeader(HttpHeaders.SET_COOKIE, accessCookie.toString());
        ResponseCookie refreshCookie = ResponseCookie
                .from("refreshToken", authResponse.getRefreshToken())
                .httpOnly(true)
                .secure(true)
                .path("/")
                .maxAge(60 * 6)
                .sameSite("Strict")
                .build();

        httpResponse.addHeader(HttpHeaders.SET_COOKIE, refreshCookie.toString());
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("message","Sign In Successful");
        response.put("data", authResponse.getSignInResponse());
        return ResponseEntity.ok(response);
    }
    @PostMapping("refresh-token")
    public ResponseEntity refreshToken(@CookieValue("refreshToken") String refreshToken,  HttpServletResponse httpResponse) {
        Map<String, Object> response =  authenticationService.refreshToken(refreshToken);
        String newAccessToken = (String) response.get("accessToken");
        ResponseCookie accessCookie = ResponseCookie
                .from("accessToken", newAccessToken)
                .httpOnly(true)
                .secure(true)
                .path("/")
                .maxAge(60*5)
                .sameSite("Strict")
                .build();
        httpResponse.addHeader(HttpHeaders.SET_COOKIE, accessCookie.toString());
        return ResponseEntity.ok().body(Map.of("message", "Token refreshed"));
    }
    @PostMapping("logout")
    public ResponseEntity logout(@CookieValue(name = "refreshToken", required = false) String refreshToken) {
        authenticationService.logoutOfSystem(refreshToken);
        Map<String, Object> res = new LinkedHashMap<>();
        res.put("message", "Logout successfully");
        return ResponseEntity.ok(res);
    }
}
