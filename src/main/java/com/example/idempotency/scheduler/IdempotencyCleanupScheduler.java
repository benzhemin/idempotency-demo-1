package com.example.idempotency.scheduler;

import com.example.idempotency.service.IdempotencyService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Scheduled task to clean up expired idempotency records
 */
@Component
public class IdempotencyCleanupScheduler {
    
    private static final Logger log = LoggerFactory.getLogger(IdempotencyCleanupScheduler.class);
    private final IdempotencyService idempotencyService;
    
    public IdempotencyCleanupScheduler(IdempotencyService idempotencyService) {
        this.idempotencyService = idempotencyService;
    }
    
    /**
     * Runs every hour at the top of the hour to clean up expired records
     */
    @Scheduled(cron = "0 0 * * * *")
    public void cleanupExpiredRecords() {
        log.info("Starting idempotency record cleanup");
        try {
            long deleted = idempotencyService.cleanupExpiredRecords();
            log.info("Idempotency cleanup completed. Deleted {} records", deleted);
        } catch (Exception e) {
            log.error("Error during idempotency cleanup", e);
        }
    }
}
