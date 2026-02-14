package com.example.idempotency.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

import java.time.LocalDateTime;

/**
 * JPA entity for storing idempotent request responses.
 * Enables replaying cached responses for duplicate requests.
 */
@Entity
@Table(name = "idempotency_records", indexes = {
    @Index(name = "idx_idempotency_key", columnList = "idempotency_key", unique = true),
    @Index(name = "idx_expires_at", columnList = "expires_at")
})
public class IdempotencyRecord {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;
    
    @Column(nullable = false, unique = true, length = 255)
    private String idempotencyKey;
    
    @Column(nullable = false)
    private String requestMethod;
    
    @Column(nullable = false, length = 512)
    private String requestPath;
    
    @Column(nullable = false)
    private Integer responseStatus;
    
    @Column(columnDefinition = "TEXT")
    private String responseBody;
    
    @Column(columnDefinition = "TEXT")
    private String responseHeaders;
    
    @Column(nullable = false)
    private LocalDateTime createdAt;
    
    @Column(nullable = false)
    private LocalDateTime expiresAt;
    
    public IdempotencyRecord() {}
    
    public IdempotencyRecord(String id, String idempotencyKey, String requestMethod, String requestPath,
                            Integer responseStatus, String responseBody, String responseHeaders,
                            LocalDateTime createdAt, LocalDateTime expiresAt) {
        this.id = id;
        this.idempotencyKey = idempotencyKey;
        this.requestMethod = requestMethod;
        this.requestPath = requestPath;
        this.responseStatus = responseStatus;
        this.responseBody = responseBody;
        this.responseHeaders = responseHeaders;
        this.createdAt = createdAt;
        this.expiresAt = expiresAt;
    }
    
    /**
     * Checks if this record has expired
     */
    public boolean isExpired() {
        return LocalDateTime.now().isAfter(expiresAt);
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getIdempotencyKey() { return idempotencyKey; }
    public void setIdempotencyKey(String idempotencyKey) { this.idempotencyKey = idempotencyKey; }
    public String getRequestMethod() { return requestMethod; }
    public void setRequestMethod(String requestMethod) { this.requestMethod = requestMethod; }
    public String getRequestPath() { return requestPath; }
    public void setRequestPath(String requestPath) { this.requestPath = requestPath; }
    public Integer getResponseStatus() { return responseStatus; }
    public void setResponseStatus(Integer responseStatus) { this.responseStatus = responseStatus; }
    public String getResponseBody() { return responseBody; }
    public void setResponseBody(String responseBody) { this.responseBody = responseBody; }
    public String getResponseHeaders() { return responseHeaders; }
    public void setResponseHeaders(String responseHeaders) { this.responseHeaders = responseHeaders; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getExpiresAt() { return expiresAt; }
    public void setExpiresAt(LocalDateTime expiresAt) { this.expiresAt = expiresAt; }
}
