package com.example.idempotency.interceptor;

import com.example.idempotency.annotation.Idempotent;
import com.example.idempotency.dto.IdempotencyResponse;
import com.example.idempotency.service.IdempotencyService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.PrintWriter;

/**
 * Spring interceptor that intercepts requests to @Idempotent endpoints
 * and manages idempotency key tracking and response caching.
 */
@Component
public class IdempotencyInterceptor implements HandlerInterceptor {
    
    private static final Logger log = LoggerFactory.getLogger(IdempotencyInterceptor.class);
    private final IdempotencyService idempotencyService;
    
    public IdempotencyInterceptor(IdempotencyService idempotencyService) {
        this.idempotencyService = idempotencyService;
    }
    private static final String IDEMPOTENCY_KEY_ATTR = "idempotency_key";
    private static final String IDEMPOTENCY_TTL_ATTR = "idempotency_ttl";
    
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response,
                            Object handler) throws Exception {
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }
        
        HandlerMethod handlerMethod = (HandlerMethod) handler;
        Idempotent idempotentAnnotation = handlerMethod.getMethodAnnotation(Idempotent.class);
        
        // If method is not annotated as @Idempotent, proceed normally
        if (idempotentAnnotation == null) {
            return true;
        }
        
        // Only apply idempotency to POST, PUT, PATCH (not GET, DELETE)
        String method = request.getMethod();
        if (!isIdempotentMethod(method)) {
            log.warn("@Idempotent annotation used on non-idempotent HTTP method: {}", method);
            return true;
        }
        
        String headerName = idempotentAnnotation.headerName();
        String idempotencyKey = request.getHeader(headerName);
        
        // Missing idempotency key is an error
        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            response.setStatus(HttpStatus.BAD_REQUEST.value());
            response.setContentType("application/json");
            try (PrintWriter writer = response.getWriter()) {
                writer.write("{\"error\": \"Missing required header: " + headerName + "\"}");
            }
            return false;
        }
        
        // Validate idempotency key format
        if (!idempotencyService.isValidIdempotencyKey(idempotencyKey)) {
            response.setStatus(HttpStatus.BAD_REQUEST.value());
            response.setContentType("application/json");
            try (PrintWriter writer = response.getWriter()) {
                writer.write("{\"error\": \"Invalid idempotency key format\"}");
            }
            return false;
        }
        
        // Check if we've already processed this request
        var cachedResponse = idempotencyService.getResult(idempotencyKey);
        if (cachedResponse.isPresent()) {
            IdempotencyResponse cached = cachedResponse.get();
            log.info("Returning cached response for idempotency key: {}", idempotencyKey);
            
            response.setStatus(cached.getStatus());
            if (cached.getHeaders() != null) {
                cached.getHeaders().forEach((headerKey, headerValues) -> {
                    if (!headerValues.isEmpty()) {
                        response.setHeader(headerKey, headerValues.get(0));
                    }
                });
            }
            response.setHeader("X-Idempotency-Replayed", "true");
            
            try (PrintWriter writer = response.getWriter()) {
                String body = cached.getBody();
                if (body != null) {
                    writer.write(body);
                }
            }
            return false; // Don't proceed to handler
        }
        
        // Store in request attributes for use in response wrapper
        request.setAttribute(IDEMPOTENCY_KEY_ATTR, idempotencyKey);
        request.setAttribute(IDEMPOTENCY_TTL_ATTR, idempotentAnnotation.ttlSeconds());
        
        return true; // Proceed to handler
    }
    
    private boolean isIdempotentMethod(String method) {
        return method.equalsIgnoreCase("POST") || 
               method.equalsIgnoreCase("PUT") || 
               method.equalsIgnoreCase("PATCH");
    }
}
