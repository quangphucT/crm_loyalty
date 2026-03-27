package com.crm.loyalty_hub.modules.auth.repository;

import com.crm.loyalty_hub.modules.auth.entity.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, UUID> {
    Optional<RefreshToken> findByUserIdAndDeviceInfoAndToken(UUID userId, String deviceInfo, String token);
}
