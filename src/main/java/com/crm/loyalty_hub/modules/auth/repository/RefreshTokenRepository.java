package com.crm.loyalty_hub.modules.auth.repository;

import com.crm.loyalty_hub.modules.auth.entity.RefreshToken;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, UUID> {
    Optional<RefreshToken> findByUserIdAndDeviceInfoAndToken(UUID userId, String deviceInfo, String token);
    // Lấy batch token đã expired hoặc revoked
    List<RefreshToken> findTop1000ByExpiredAtBeforeOrRevokedTrue(Date now);

    // Xóa theo danh sách id
    @Modifying
    @Transactional
    @Query(value = "DELETE FROM refresh_token WHERE id IN :ids", nativeQuery = true)
    int deleteByIds(List<UUID> ids);
}
