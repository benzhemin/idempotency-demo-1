package com.example.idempotency.repository;

import com.example.idempotency.entity.IdempotencyRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface IdempotencyRepository extends JpaRepository<IdempotencyRecord, String> {
    
    /**
     * Find an idempotency record by key (only non-expired records)
     */
    @Query("SELECT r FROM IdempotencyRecord r WHERE r.idempotencyKey = ?1 AND r.expiresAt > CURRENT_TIMESTAMP")
    Optional<IdempotencyRecord> findValidByKey(String key);
    
    /**
     * Delete expired records (cleanup operation)
     */
    long deleteByExpiresAtBefore(LocalDateTime expiresAt);
}
