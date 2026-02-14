package com.example.payment.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class PaymentResponseDTO {
    private String paymentId;
    private String status;
    private BigDecimal amount;
    private String currency;
    private String description;
    private String orderId;
    private LocalDateTime processedAt;
    private String message;

    public PaymentResponseDTO() {}

    public PaymentResponseDTO(String paymentId, String status, BigDecimal amount, String currency,
                             String description, String orderId, LocalDateTime processedAt, String message) {
        this.paymentId = paymentId;
        this.status = status;
        this.amount = amount;
        this.currency = currency;
        this.description = description;
        this.orderId = orderId;
        this.processedAt = processedAt;
        this.message = message;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String paymentId;
        private String status;
        private BigDecimal amount;
        private String currency;
        private String description;
        private String orderId;
        private LocalDateTime processedAt;
        private String message;

        public Builder paymentId(String paymentId) { this.paymentId = paymentId; return this; }
        public Builder status(String status) { this.status = status; return this; }
        public Builder amount(BigDecimal amount) { this.amount = amount; return this; }
        public Builder currency(String currency) { this.currency = currency; return this; }
        public Builder description(String description) { this.description = description; return this; }
        public Builder orderId(String orderId) { this.orderId = orderId; return this; }
        public Builder processedAt(LocalDateTime processedAt) { this.processedAt = processedAt; return this; }
        public Builder message(String message) { this.message = message; return this; }

        public PaymentResponseDTO build() {
            return new PaymentResponseDTO(paymentId, status, amount, currency, description, orderId, processedAt, message);
        }
    }

    public String getPaymentId() { return paymentId; }
    public void setPaymentId(String paymentId) { this.paymentId = paymentId; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getOrderId() { return orderId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }
    public LocalDateTime getProcessedAt() { return processedAt; }
    public void setProcessedAt(LocalDateTime processedAt) { this.processedAt = processedAt; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
