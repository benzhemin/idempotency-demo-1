package com.example.payment.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/")
public class HealthController {

    @GetMapping("health")
    public ResponseEntity<Map<String, String>> health() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "UP");
        response.put("service", "Idempotency Demo");
        return ResponseEntity.ok(response);
    }

    @GetMapping("info")
    public ResponseEntity<Map<String, String>> info() {
        Map<String, String> response = new HashMap<>();
        response.put("name", "Idempotency Demo Application");
        response.put("version", "1.0.0");
        response.put("description", "Production-ready idempotency implementation for Spring Boot");
        response.put("endpoints", "POST /api/payments, PUT /api/payments/{id}, GET /api/payments/{id}");
        response.put("documentation", "See README.md for usage examples");
        return ResponseEntity.ok(response);
    }
}
