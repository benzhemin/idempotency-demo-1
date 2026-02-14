package com.example.idempotency.interceptor;

import com.example.idempotency.service.IdempotencyService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Filter that captures responses from @Idempotent endpoints
 * and stores them in the idempotency cache.
 */
@Component
public class IdempotencyFilter extends OncePerRequestFilter {
    
    private static final Logger log = LoggerFactory.getLogger(IdempotencyFilter.class);
    private final IdempotencyService idempotencyService;
    
    public IdempotencyFilter(IdempotencyService idempotencyService) {
        this.idempotencyService = idempotencyService;
    }
    private static final String IDEMPOTENCY_KEY_ATTR = "idempotency_key";
    private static final String IDEMPOTENCY_TTL_ATTR = "idempotency_ttl";
    
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                   FilterChain filterChain) throws ServletException, IOException {
        
        // Check if this request has an idempotency key (set by interceptor)
        String idempotencyKey = (String) request.getAttribute(IDEMPOTENCY_KEY_ATTR);
        
        // If no idempotency key, skip this filter
        if (idempotencyKey == null) {
            filterChain.doFilter(request, response);
            return;
        }
        
        // Wrap response to capture output
        CachedResponseWrapper wrappedResponse = new CachedResponseWrapper(response);
        
        try {
            // Continue filter chain with wrapped response
            filterChain.doFilter(request, wrappedResponse);
        } finally {
            // After request is processed, store the response
            storeResponseIfSuccessful(idempotencyKey, request, wrappedResponse);
            
            // Copy wrapped response to actual response
            copyResponse(wrappedResponse, response);
        }
    }
    
    private void storeResponseIfSuccessful(String idempotencyKey, HttpServletRequest request,
                                          CachedResponseWrapper wrappedResponse) {
        try {
            int status = wrappedResponse.getStatus();
            
            // Store successful responses (2xx, 3xx, 4xx status codes)
            // Don't store 5xx errors as they indicate a server issue that should be retried
            if (status < 500) {
                String responseBody;
                try {
                    responseBody = wrappedResponse.getCachedBody();
                } catch (IOException e) {
                    log.error("Error getting cached body for key: {}", idempotencyKey, e);
                    return;
                }
                long ttl = (Long) request.getAttribute(IDEMPOTENCY_TTL_ATTR);
                
                HttpHeaders headers = new HttpHeaders();
                wrappedResponse.getHeaderNames().forEach(name ->
                    headers.set(name, wrappedResponse.getHeader(name))
                );
                
                idempotencyService.storeResult(
                    idempotencyKey,
                    request.getMethod(),
                    request.getRequestURI(),
                    status,
                    responseBody,
                    headers,
                    ttl
                );
                
                log.debug("Stored idempotency response for key: {} with status: {}", 
                         idempotencyKey, status);
            } else {
                log.debug("Not storing idempotency response for 5xx error (status: {})", status);
            }
        } catch (Exception e) {
            // Log but don't rethrow - failures to cache shouldn't break the response
            log.error("Failed to store idempotency response for key: {}", idempotencyKey, e);
        }
    }
    
    private void copyResponse(CachedResponseWrapper wrappedResponse, HttpServletResponse response)
            throws IOException {
        
        // Copy headers
        for (String headerName : wrappedResponse.getHeaderNames()) {
            // Skip Content-Length as it may have changed
            if (!headerName.equalsIgnoreCase("Content-Length")) {
                response.setHeader(headerName, wrappedResponse.getHeader(headerName));
            }
        }
        
        // Copy body
        try {
            String body = wrappedResponse.getCachedBody();
            if (body != null && !body.isEmpty()) {
                response.setContentLength(body.length());
                response.getWriter().write(body);
            }
        } catch (IOException e) {
            log.error("Error copying response body", e);
            throw e;
        }
    }
}
