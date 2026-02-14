package com.example.idempotency.service;

import com.example.idempotency.dto.IdempotencyResponse;
import com.example.idempotency.entity.IdempotencyRecord;
import com.example.idempotency.repository.IdempotencyRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class IdempotencyService {
    
    private static final Logger log = LoggerFactory.getLogger(IdempotencyService.class);
    private final IdempotencyRepository repository;
    
    public IdempotencyService(IdempotencyRepository repository) {
        this.repository = repository;
    }
    
    /**
     * Stores the result of an idempotent operation
     */
    @Transactional
    public void storeResult(String idempotencyKey, String method, String path,
                           int status, String responseBody, HttpHeaders headers,
                           long ttlSeconds) {
        try {
            IdempotencyRecord record = new IdempotencyRecord();
            record.setIdempotencyKey(idempotencyKey);
            record.setRequestMethod(method);
            record.setRequestPath(path);
            record.setResponseStatus(status);
            record.setResponseBody(responseBody);
            record.setResponseHeaders(serializeHeaders(headers));
            record.setCreatedAt(LocalDateTime.now());
            record.setExpiresAt(LocalDateTime.now().plusSeconds(ttlSeconds));
            
            repository.save(record);
            log.debug("Stored idempotency result for key: {}", idempotencyKey);
        } catch (Exception e) {
            log.error("Failed to store idempotency result for key: {}", idempotencyKey, e);
            // Don't throw - idempotency failures should not break the response
        }
    }
    
    /**
     * Retrieves a cached response for an idempotent operation
     */
    @Transactional(readOnly = true)
    public Optional<IdempotencyResponse> getResult(String idempotencyKey) {
        return repository.findValidByKey(idempotencyKey)
            .map(this::mapToResponse);
    }
    
    /**
     * Cleanup expired idempotency records (should be scheduled)
     */
    @Transactional
    public long cleanupExpiredRecords() {
        long deleted = repository.deleteByExpiresAtBefore(LocalDateTime.now());
        log.info("Cleaned up {} expired idempotency records", deleted);
        return deleted;
    }
    
    /**
     * Validates idempotency key format (UUID v4 recommended)
     */
    public boolean isValidIdempotencyKey(String key) {
        if (key == null || key.isBlank()) {
            return false;
        }
        if (key.length() > 255) {
            return false;
        }
        // Can optionally validate UUID format here
        return true;
    }
    
    private IdempotencyResponse mapToResponse(IdempotencyRecord record) {
        return IdempotencyResponse.builder()
            .status(record.getResponseStatus())
            .body(record.getResponseBody())
            .headers(deserializeHeaders(record.getResponseHeaders()))
            .build();
    }
    
    private String serializeHeaders(HttpHeaders headers) {
        if (headers == null || headers.isEmpty()) {
            return "{}";
        }
        Map<String, String> map = new LinkedHashMap<>();
        // Store only relevant response headers (exclude sensitive/volatile ones)
        List<String> includedHeaders = Arrays.asList(
            "content-type", "content-length", "cache-control"
        );
        
        headers.forEach((key, values) -> {
            if (includedHeaders.contains(key.toLowerCase()) && !values.isEmpty()) {
                map.put(key, values.get(0));
            }
        });
        
        return map.toString();
    }
    
    private HttpHeaders deserializeHeaders(String headersStr) {
        HttpHeaders headers = new HttpHeaders();
        if (headersStr == null || headersStr.equals("{}")) {
            return headers;
        }
        
        // Simple parsing - in production, use JSON deserialization (Jackson/Gson)
        headersStr = headersStr.substring(1, headersStr.length() - 1); // Remove {}
        if (!headersStr.isBlank()) {
            String[] pairs = headersStr.split(", ");
            for (String pair : pairs) {
                String[] kv = pair.split("=", 2);
                if (kv.length == 2) {
                    headers.set(kv[0], kv[1]);
                }
            }
        }
        return headers;
    }
}
