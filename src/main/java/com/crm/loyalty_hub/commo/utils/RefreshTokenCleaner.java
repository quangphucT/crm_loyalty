package com.crm.loyalty_hub.commo.utils;

import com.crm.loyalty_hub.modules.auth.entity.RefreshToken;
import com.crm.loyalty_hub.modules.auth.repository.RefreshTokenRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@Component
public class RefreshTokenCleaner {

    private static final Logger logger = LoggerFactory.getLogger(RefreshTokenCleaner.class);

    private final RefreshTokenRepository refreshTokenRepository;

    public RefreshTokenCleaner(RefreshTokenRepository refreshTokenRepository) {
        this.refreshTokenRepository = refreshTokenRepository;
    }

    // Test nhanh: chạy mỗi 2 phút
    @Scheduled(cron = "0 */2 * * * ?")
    public void cleanTokens() {
        int totalDeleted = 0;
        List<RefreshToken> batch;
        do {
            batch = refreshTokenRepository.findTop1000ByExpiredAtBeforeOrRevokedTrue(new Date());

            if (!batch.isEmpty()) {
                List<UUID> idsToDelete = new ArrayList<>();
                for (RefreshToken token : batch) {
                    idsToDelete.add(token.getId());
                }

                int deleted = refreshTokenRepository.deleteByIds(idsToDelete);
                totalDeleted += deleted;

                logger.info("Deleted {} tokens in this batch", deleted);
            }
        } while (!batch.isEmpty());

        logger.info("Total deleted tokens this run: {}", totalDeleted);
    }
}