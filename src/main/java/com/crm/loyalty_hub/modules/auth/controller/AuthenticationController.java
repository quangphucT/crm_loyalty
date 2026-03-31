package com.crm.loyalty_hub.modules.auth.controller;
import com.crm.loyalty_hub.commo.exception.NotFoundException;
import com.crm.loyalty_hub.commo.exception.TokenExpiredException;
import com.crm.loyalty_hub.commo.exception.TokenInValidException;
import com.crm.loyalty_hub.commo.exception.TokenRevokedException;
import com.crm.loyalty_hub.commo.validation.sequence.AuthValidationOrder;
import com.crm.loyalty_hub.modules.auth.dto.AuthResponse;
import com.crm.loyalty_hub.modules.auth.dto.LoginRequest;
import com.crm.loyalty_hub.modules.auth.dto.LogoutRequest;
import com.crm.loyalty_hub.modules.auth.dto.RegisterRequest;
import com.crm.loyalty_hub.modules.auth.service.AuthenticationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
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
    public ResponseEntity login(@Validated(AuthValidationOrder.class) @RequestBody LoginRequest loginRequest) {
        AuthResponse authResponse = authenticationService.login(loginRequest);
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("message", "Login Successfully");
        response.put("data", authResponse);
        return ResponseEntity.ok(response);
    }
    @PostMapping("/refresh-token")
    public ResponseEntity<?> refreshToken(@CookieValue(value = "refreshToken", required = false) String refreshToken) {
        if (refreshToken == null) {
            // Cookie hết hạn hoặc không có → báo lỗi rõ ràng
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Refresh token missing or expired"));
        }
        try {
            Map<String, Object> response = authenticationService.refreshToken(refreshToken);
            return ResponseEntity.ok(response);
        } catch (TokenExpiredException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Refresh token expired. Please login again."));
        } catch (TokenInValidException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Invalid refresh token"));
        } catch (TokenRevokedException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Refresh token revoked"));
        } catch (NotFoundException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Refresh token not found"));
        }
    }
    @PostMapping("logout")
    public ResponseEntity logout(@RequestBody LogoutRequest LogoutRequest ) {
        if (LogoutRequest == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Refresh token missing"));
        }
        if(LogoutRequest != null){
            authenticationService.logoutOfSystem(LogoutRequest);
        }

        Map<String, Object> res = new LinkedHashMap<>();
        res.put("message", "Logout successfully");
        return ResponseEntity.ok(res);
    }
}
