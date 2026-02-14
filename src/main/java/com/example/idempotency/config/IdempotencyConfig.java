package com.example.idempotency.config;

import com.example.idempotency.interceptor.IdempotencyInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Spring configuration for idempotency feature
 */
@Configuration
@EnableScheduling
public class IdempotencyConfig implements WebMvcConfigurer {
    
    private final IdempotencyInterceptor idempotencyInterceptor;
    
    public IdempotencyConfig(IdempotencyInterceptor idempotencyInterceptor) {
        this.idempotencyInterceptor = idempotencyInterceptor;
    }
    
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(idempotencyInterceptor)
            .addPathPatterns("/**")
            .excludePathPatterns(
                "/health",
                "/metrics",
                "/swagger-ui/**",
                "/v3/api-docs/**"
            );
    }
}
