package com.crm.loyalty_hub.modules.auth.service;

import com.crm.loyalty_hub.commo.exception.NotFoundException;
import com.crm.loyalty_hub.commo.exception.TokenExpiredException;
import com.crm.loyalty_hub.commo.exception.TokenInValidException;
import com.crm.loyalty_hub.commo.exception.TokenRevokedException;
import com.crm.loyalty_hub.modules.auth.entity.RefreshToken;
import com.crm.loyalty_hub.modules.auth.entity.User;
import com.crm.loyalty_hub.modules.auth.repository.AuthenticationRepository;
import com.crm.loyalty_hub.modules.auth.repository.RefreshTokenRepository;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.UUID;

@Service
public class TokenService {
    @Autowired
    AuthenticationRepository authenticationRepository;
    @Autowired
    RefreshTokenRepository refreshTokenRepository;
    @Value("${jwt.secret}")
    private String SECRET_KEY;
    @Value("${jwt.access.expiration}")
    private long accessTokenExp;
    @Value("${jwt.refresh.expiration}")
    private long refreshTokenExp;
    private SecretKey getSignInKey(){
        byte[] keyBytes = Decoders.BASE64.decode(SECRET_KEY);
        return Keys.hmacShaKeyFor(keyBytes);
    }
    @Autowired
    private HttpServletRequest request;
    private String getClientIp() {
        String xfHeader = request.getHeader("X-Forwarded-For");
        if (xfHeader == null) {
            return request.getRemoteAddr();
        }
        return xfHeader.split(",")[0];
    }
    private String getDeviceInfo() {
        return request.getHeader("User-Agent");
    }
    public String generateAccessToken(User user) {
        String accessToken = Jwts.builder()
                .subject(user.getId() +"")
                .claim("role", user.getRole().name())
                .claim("type", "access")
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + accessTokenExp ))
                .signWith(getSignInKey())
                .compact();
                 return accessToken;
    }
    public String generateRefreshToken(User user, UUID deviceId) {
        String refreshToken = Jwts.builder()
                .subject(user.getId() + "")
                .claim("role", user.getRole().name())
                .claim("deviceInfo", getDeviceInfo())
                .claim("ipAddress", getClientIp())
                .claim("type",  "refresh")
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + refreshTokenExp ))
                .signWith(getSignInKey())
                .compact();

        RefreshToken entity = new RefreshToken();
        entity.setToken(refreshToken);
        entity.setUser(user);
        entity.setCreatedAt(new Date());
        entity.setExpiredAt(new Date(System.currentTimeMillis() + refreshTokenExp));
        entity.setRevoked(false);
        entity.setDeviceId(deviceId);
        entity.setDeviceInfo(getDeviceInfo());
        entity.setIpAddress( getClientIp() );
        refreshTokenRepository.save(entity);

        return refreshToken;
    }
    public User verifyUserThroughToken(String token) {
        Claims claims;
        try {
            claims = Jwts.parser()
                    .verifyWith(getSignInKey())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();

        } catch (ExpiredJwtException e) {
            claims = e.getClaims();
            String tokenType = claims.get("type", String.class);
            if ("refresh".equals(tokenType)) {
                throw new TokenExpiredException("Refresh token expired");
            } else {
                throw new TokenExpiredException("Access token expired");
            }
        } catch (JwtException e) {
            throw new TokenInValidException("Invalid access token");
        }

        String tokenType = claims.get("type", String.class);
        if (!"access".equals(tokenType)) {
            throw new TokenInValidException("Invalid token type");
        }
        String subject = claims.getSubject();
        UUID id;
        try {
            id = UUID.fromString(subject);
        } catch (IllegalArgumentException e) {
            throw new TokenInValidException("Invalid token subject");
        }
        User user = authenticationRepository.findUserById(id);
        return user;
    }
    public RefreshToken verifyRefreshToken(String refreshToken) {
        Claims claims;
        try {
            claims = Jwts.parser()
                    .verifyWith(getSignInKey())
                    .build()
                    .parseSignedClaims(refreshToken)
                    .getPayload();

        } catch (ExpiredJwtException e) {
            throw new TokenExpiredException("Refresh token expired");
        } catch (JwtException e) {
            throw new TokenInValidException("Invalid refresh token");
        }
        UUID userId   = UUID.fromString(claims.getSubject());
        String deviceInformation = claims.get("deviceInfo",  String.class);
        RefreshToken refreshTokenInDB = refreshTokenRepository.findByUserIdAndDeviceInfoAndToken(userId, deviceInformation, refreshToken).orElseThrow(() -> new NotFoundException("RefreshToken not found!"));
        if(refreshTokenInDB.isRevoked()){
            throw new TokenRevokedException("Refresh token revoked!");
        }
        return refreshTokenInDB;
    }
}
