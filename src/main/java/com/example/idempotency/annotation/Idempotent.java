package com.example.idempotency.annotation;

import java.lang.annotation.*;

/**
 * Marks a handler method as idempotent.
 * The idempotency key is extracted from the configured header (default: Idempotency-Key).
 */
@Target({ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Idempotent {
    /**
     * Header name containing the idempotency key
     */
    String headerName() default "Idempotency-Key";
    
    /**
     * TTL for storing idempotency results in seconds
     */
    long ttlSeconds() default 3600; // 1 hour default
}
