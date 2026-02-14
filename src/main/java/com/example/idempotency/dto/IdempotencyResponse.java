package com.example.idempotency.dto;

import org.springframework.http.HttpHeaders;

/**
 * DTO representing a cached idempotent response
 */
public class IdempotencyResponse {
    private int status;
    private String body;
    private HttpHeaders headers;

    public IdempotencyResponse() {}
    public IdempotencyResponse(int status, String body, HttpHeaders headers) {
        this.status = status;
        this.body = body;
        this.headers = headers;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private int status;
        private String body;
        private HttpHeaders headers;
        public Builder status(int status) { this.status = status; return this; }
        public Builder body(String body) { this.body = body; return this; }
        public Builder headers(HttpHeaders headers) { this.headers = headers; return this; }
        public IdempotencyResponse build() { return new IdempotencyResponse(status, body, headers); }
    }

    public int getStatus() { return status; }
    public void setStatus(int status) { this.status = status; }
    public String getBody() { return body; }
    public void setBody(String body) { this.body = body; }
    public HttpHeaders getHeaders() { return headers; }
    public void setHeaders(HttpHeaders headers) { this.headers = headers; }
}
