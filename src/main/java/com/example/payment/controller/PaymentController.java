package com.example.payment.controller;

import com.example.idempotency.annotation.Idempotent;
import com.example.payment.dto.PaymentRequest;
import com.example.payment.dto.PaymentResponseDTO;
import com.example.payment.service.PaymentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * Example controller demonstrating idempotency usage.
 * All POST endpoints are protected with @Idempotent annotation.
 */
@RestController
@RequestMapping("/api/payments")
public class PaymentController {
    
    private static final Logger log = LoggerFactory.getLogger(PaymentController.class);
    private final PaymentService paymentService;
    
    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }
    
    /**
     * Create a payment with idempotency protection.
     *
     * Request Headers:
     *   Idempotency-Key: unique key (UUID recommended)
     *
     * Example:
     *   POST /api/payments
     *   Idempotency-Key: 550e8400-e29b-41d4-a716-446655440000
     *   Content-Type: application/json
     *   {"amount": 100.00, "currency": "USD", "description": "Order #123"}
     *
     * Response:
     *   201 Created
     *   X-Idempotency-Replayed: false (or true for duplicate requests)
     */
    @PostMapping
    @Idempotent(headerName = "Idempotency-Key", ttlSeconds = 3600)
    public ResponseEntity<PaymentResponseDTO> createPayment(
            @RequestBody PaymentRequest request,
            @RequestHeader("Idempotency-Key") String idempotencyKey) {
        
        log.info("Processing payment with idempotency key: {}", idempotencyKey);
        PaymentResponseDTO response = paymentService.processPayment(request);
        
        return ResponseEntity
            .status(HttpStatus.CREATED)
            .header("X-Payment-Id", response.getPaymentId())
            .body(response);
    }
    
    /**
     * Update a payment with idempotency protection.
     *
     * Request Headers:
     *   Idempotency-Key: unique key (UUID recommended)
     */
    @PutMapping("/{paymentId}")
    @Idempotent(headerName = "Idempotency-Key", ttlSeconds = 1800)
    public ResponseEntity<PaymentResponseDTO> updatePayment(
            @PathVariable String paymentId,
            @RequestBody PaymentRequest request,
            @RequestHeader("Idempotency-Key") String idempotencyKey) {
        
        log.info("Updating payment {} with idempotency key: {}", paymentId, idempotencyKey);
        PaymentResponseDTO response = paymentService.updatePayment(paymentId, request);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Get payment (no idempotency needed for idempotent GET requests)
     */
    @GetMapping("/{paymentId}")
    public ResponseEntity<PaymentResponseDTO> getPayment(@PathVariable String paymentId) {
        PaymentResponseDTO response = paymentService.getPayment(paymentId);
        return ResponseEntity.ok(response);
    }
}
