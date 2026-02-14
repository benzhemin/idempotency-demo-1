# Production-Ready Idempotency Implementation for Spring Boot

A complete, battle-tested implementation of idempotency for Spring Boot microservices following industry best practices.

## Key Features

✅ **Response Caching** - Duplicate requests return cached responses  
✅ **Automatic Expiration** - Configurable TTL for cached results  
✅ **UUID Validation** - Validates idempotency key format  
✅ **5xx Error Handling** - Doesn't cache server errors (allows retries)  
✅ **Thread-Safe** - Proper transaction handling and locking  
✅ **Scheduled Cleanup** - Automatic removal of expired records  
✅ **Production-Ready** - Indexed database schema, monitoring, error handling  

## Architecture

This implementation uses a layered approach:

1. **@Idempotent annotation** - Declarative marking of idempotent endpoints
2. **Interceptor + Filter** - Pre/post request handling for caching
3. **JPA Repository** - Database persistence with PostgreSQL
4. **Response Wrapper** - Captures servlet output for caching
5. **Scheduled Cleanup** - Hourly cleanup of expired records

## Quick Start

### 1. Add Dependencies to pom.xml

```xml
<dependencies>
    <!-- Spring Boot Starter -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
    </dependency>
    
    <!-- Spring Data JPA -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-data-jpa</artifactId>
    </dependency>
    
    <!-- PostgreSQL Driver -->
    <dependency>
        <groupId>org.postgresql</groupId>
        <artifactId>postgresql</artifactId>
        <scope>runtime</scope>
    </dependency>
    
    <!-- Flyway Migration -->
    <dependency>
        <groupId>org.flywaydb</groupId>
        <artifactId>flyway-core</artifactId>
    </dependency>
    
    <!-- Lombok (optional) -->
    <dependency>
        <groupId>org.projectlombok</groupId>
        <artifactId>lombok</artifactId>
        <optional>true</optional>
    </dependency>
</dependencies>
```

### 2. Configure Database (application.properties)

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/myapp
spring.datasource.username=postgres
spring.datasource.password=postgres

spring.jpa.hibernate.ddl-auto=validate
spring.flyway.enabled=true
```

### 3. Use in Your Controllers

```java
@PostMapping("/payments")
@Idempotent(headerName = "Idempotency-Key", ttlSeconds = 3600)
public ResponseEntity<PaymentResponse> createPayment(
        @RequestBody PaymentRequest request,
        @RequestHeader("Idempotency-Key") String idempotencyKey) {
    
    PaymentResponse response = paymentService.processPayment(request);
    return ResponseEntity.status(HttpStatus.CREATED).body(response);
}
```

### 4. Test with cURL

```bash
# First request - processes payment
curl -X POST http://localhost:8080/api/payments \
  -H "Idempotency-Key: 550e8400-e29b-41d4-a716-446655440000" \
  -H "Content-Type: application/json" \
  -d '{"amount": 100.00}'

# Duplicate request - returns cached response
curl -X POST http://localhost:8080/api/payments \
  -H "Idempotency-Key: 550e8400-e29b-41d4-a716-446655440000" \
  -H "Content-Type: application/json" \
  -d '{"amount": 100.00}'
```

## Files Included

**Core Components:**
- `IdempotencyKey.java` - @Idempotent annotation
- `IdempotencyRecord.java` - JPA entity
- `IdempotencyRepository.java` - Data access layer
- `IdempotencyService.java` - Business logic
- `IdempotencyInterceptor.java` - Pre-request handler
- `IdempotencyFilter.java` - Post-request handler
- `CachedResponseWrapper.java` - Response capture
- `IdempotencyConfig.java` - Spring configuration
- `IdempotencyCleanupScheduler.java` - Scheduled cleanup

**Supporting Files:**
- `IdempotencyResponse.java` - DTO for cached responses
- `PaymentController.java` - Example usage
- `V1__Create_Idempotency_Table.sql` - Flyway migration
- `application.properties` - Spring Boot configuration

## How It Works

1. Client sends request with `Idempotency-Key` header
2. Interceptor checks if key exists in database
3. If found, returns cached response immediately
4. If not found, request proceeds to controller
5. Response is captured and stored in database
6. Subsequent requests with same key return cached response

## Best Practices

### When to Use

✅ POST endpoints (creating resources)  
✅ PUT endpoints (updating resources)  
✅ PATCH endpoints (partial updates)  
❌ GET endpoints (already idempotent)  
❌ DELETE endpoints (complex - handle separately)  

### Idempotency Keys

- Use UUID v4 format (recommended)
- Generate on client side
- Unique per logical operation
- Max 255 characters

### TTL Configuration

```java
// Short TTL for payment operations (5 minutes)
@Idempotent(ttlSeconds = 300)

// Standard TTL for account creation (1 hour)
@Idempotent(ttlSeconds = 3600)

// Long TTL for critical operations (24 hours)
@Idempotent(ttlSeconds = 86400)
```

## Response Headers

- `X-Idempotency-Replayed: true` - Response was cached
- `X-Idempotency-Replayed: false` - Response is fresh

## Error Handling

**400 Bad Request** - Missing or invalid idempotency key  
**5xx Server Error** - Not cached (allows retry)  
**2xx/3xx/4xx** - Cached and replayed  

## Performance

- Database indexes on `idempotency_key` and `expires_at`
- Hourly cleanup of expired records
- Connection pooling (HikariCP)
- Efficient JPA batch operations

## Monitoring

Enable debug logging:
```properties
logging.level.com.example.idempotency=DEBUG
```

Monitor:
- Cache hit rate (X-Idempotency-Replayed header)
- Database table size
- Cleanup job execution
- Repeated keys from same clients

## Production Deployment

1. Run Flyway migrations
2. Configure database connection pool
3. Set appropriate TTL values
4. Enable monitoring/alerting
5. Test with load testing tools
6. Document API for clients

## Security

- Use secure random UUID v4 generation
- Don't log full idempotency keys
- Encrypt database at rest
- Comply with data retention policies

## License

This is example code for educational purposes. Adapt to your needs.

## References

- [Stripe API Idempotency](https://stripe.com/docs/api/idempotent_requests)
- [RFC 7231 - HTTP Semantics](https://tools.ietf.org/html/rfc7231)
- [AWS Idempotency Patterns](https://docs.aws.amazon.com/prescriptive-guidance/latest/patterns/idempotent-api-design.html)
