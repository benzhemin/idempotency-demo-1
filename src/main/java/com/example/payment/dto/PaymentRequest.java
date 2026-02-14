package com.example.payment.dto;

import java.math.BigDecimal;

public class PaymentRequest {
    private BigDecimal amount;
    private String currency;
    private String description;
    private String orderId;

    public PaymentRequest() {}

    public PaymentRequest(BigDecimal amount, String currency, String description, String orderId) {
        this.amount = amount;
        this.currency = currency;
        this.description = description;
        this.orderId = orderId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }
}
