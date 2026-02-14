package com.example.payment.service;

import com.example.payment.dto.PaymentRequest;
import com.example.payment.dto.PaymentResponseDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class PaymentService {
    
    private static final Logger log = LoggerFactory.getLogger(PaymentService.class);

    /**
     * Process a payment request.
     * In a real application, this would interact with a payment gateway.
     */
    public PaymentResponseDTO processPayment(PaymentRequest request) {
        log.info("Processing payment: amount={}, currency={}, orderId={}", 
                 request.getAmount(), request.getCurrency(), request.getOrderId());
        
        // Simulate some processing
        try {
            Thread.sleep(500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        String paymentId = "pay_" + UUID.randomUUID().toString().substring(0, 12);
        
        return PaymentResponseDTO.builder()
            .paymentId(paymentId)
            .status("SUCCESS")
            .amount(request.getAmount())
            .currency(request.getCurrency())
            .description(request.getDescription())
            .orderId(request.getOrderId())
            .processedAt(LocalDateTime.now())
            .message("Payment processed successfully")
            .build();
    }

    /**
     * Update a payment (for demo purposes)
     */
    public PaymentResponseDTO updatePayment(String paymentId, PaymentRequest request) {
        log.info("Updating payment: paymentId={}, amount={}", paymentId, request.getAmount());
        
        try {
            Thread.sleep(300);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        return PaymentResponseDTO.builder()
            .paymentId(paymentId)
            .status("UPDATED")
            .amount(request.getAmount())
            .currency(request.getCurrency())
            .description(request.getDescription())
            .orderId(request.getOrderId())
            .processedAt(LocalDateTime.now())
            .message("Payment updated successfully")
            .build();
    }

    /**
     * Get a payment by ID
     */
    public PaymentResponseDTO getPayment(String paymentId) {
        log.info("Fetching payment: {}", paymentId);
        
        return PaymentResponseDTO.builder()
            .paymentId(paymentId)
            .status("SUCCESS")
            .processedAt(LocalDateTime.now())
            .message("Payment retrieved successfully")
            .build();
    }
}
