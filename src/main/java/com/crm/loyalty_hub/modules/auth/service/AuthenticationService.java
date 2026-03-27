package com.crm.loyalty_hub.modules.auth.service;

import com.crm.loyalty_hub.commo.exception.DuplicationException;
import com.crm.loyalty_hub.modules.auth.dto.AuthResponse;
import com.crm.loyalty_hub.modules.auth.dto.LoginRequest;
import com.crm.loyalty_hub.modules.auth.dto.RegisterRequest;
import com.crm.loyalty_hub.modules.auth.dto.SignInResponse;
import com.crm.loyalty_hub.modules.auth.entity.RefreshToken;
import com.crm.loyalty_hub.modules.auth.entity.Role;
import com.crm.loyalty_hub.modules.auth.entity.User;
import com.crm.loyalty_hub.modules.auth.repository.AuthenticationRepository;
import com.crm.loyalty_hub.modules.auth.repository.RefreshTokenRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
public class AuthenticationService implements UserDetailsService {
    @Autowired
    AuthenticationRepository authenticationRepository;
    @Autowired
    PasswordEncoder passwordEncoder;
    @Autowired
    AuthenticationManager  authenticationManager;
    @Autowired
    TokenService tokenService;
    @Autowired
    RefreshTokenRepository refreshTokenRepository;
    public void register(RegisterRequest request){
        if(authenticationRepository.existsByUsername(request.getUsername())){
            throw new DuplicationException("Tên đăng nhập đã tồn tại");
        }
        Role role;
        try {
            role = Role.valueOf(request.getRole().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Role không hợp lệ");
        }
        User user = new User();
        user.setUsername(request.getUsername().toLowerCase());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(role);
        user.setCreatedAt(LocalDateTime.now());
        try {
            authenticationRepository.save(user);
        } catch (DataIntegrityViolationException ex) {
            throw new DuplicationException("Tên đăng nhập đã tồn tại");
        }
    }
    public AuthResponse login(LoginRequest loginRequest){
        try {
            Authentication authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(loginRequest.getUsername(), loginRequest.getPassword()));
            User user = (User) authentication.getPrincipal();
            String accessToken = tokenService.generateAccessToken(user);
            String refreshToken = tokenService.generateRefreshToken(user);
            SignInResponse signInResponse = new SignInResponse();
            signInResponse.setUsername(user.getUsername());
            signInResponse.setRole(user.getRole().toString());

            return new AuthResponse(signInResponse, accessToken, refreshToken);
        } catch (BadCredentialsException e) {
            throw new EntityNotFoundException("Tên đăng nhập hoặc mật khẩu không đúng");
        } catch (Exception e) {
            throw new EntityNotFoundException("Something went wrong during login");
        }
    }
    public Map<String, Object> refreshToken(String refreshToken) {
        RefreshToken tokenInDb = tokenService.verifyRefreshToken(refreshToken);
        User user = tokenInDb.getUser();
        String newAccessToken = tokenService.generateAccessToken(user);
        Map<String, Object> response = new HashMap<>();
        response.put("accessToken", newAccessToken);
        return response;
    }
    public void logoutOfSystem(String req) {
        RefreshToken refreshTokenInDB = tokenService.verifyRefreshToken(req);
        refreshTokenInDB.setRevoked(true);
        refreshTokenRepository.save(refreshTokenInDB);
    }
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = authenticationRepository.findUserByUsername(username);
        if (user == null) {
            throw new UsernameNotFoundException("Username not found");
        }
        return user;
    }
    public User getCurrentAccount() {
        User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return user;
    }
}
