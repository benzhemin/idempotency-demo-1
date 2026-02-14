# Running the Idempotency Demo Application

This guide walks you through building and running the production-ready idempotency demo application.

## Prerequisites

- Java 17 or higher
- Maven 3.8 or higher
- macOS, Linux, or Windows

## Quick Start (5 minutes)

### 1. Build the Application

```bash
cd /Users/sam/temp/empty/null/folder_1771109255_10625
mvn clean package -DskipTests
```

This downloads dependencies and compiles the application.

### 2. Run the Application

```bash
mvn spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=dev"
```

Or run the JAR directly:

```bash
java -jar target/idempotency-demo-1.0.0.jar --spring.profiles.active=dev
```

You should see output like:
```
Started IdempotencyDemoApplication in 5.234 seconds
```

### 3. Verify It's Running

```bash
curl http://localhost:8080/health
```

Expected response:
```json
{"status": "UP", "service": "Idempotency Demo"}
```

## Testing Idempotency

### Generate an Idempotency Key

```bash
python3 -c "import uuid; print(uuid.uuid4())"
# Example output: 550e8400-e29b-41d4-a716-446655440000
```

### Test 1: First Request (Fresh)

```bash
curl -X POST http://localhost:8080/api/payments \
  -H "Idempotency-Key: 550e8400-e29b-41d4-a716-446655440000" \
  -H "Content-Type: application/json" \
  -d '{
    "amount": 100.00,
    "currency": "USD",
    "description": "Order #123",
    "orderId": "order_456"
  }' | python3 -m json.tool
```

**Expected Response (201 Created)**:
```json
{
  "paymentId": "pay_a1b2c3d4e5f6",
  "status": "SUCCESS",
  "amount": 100.00,
  "currency": "USD",
  "description": "Order #123",
  "orderId": "order_456",
  "processedAt": "2026-02-14T23:50:00",
  "message": "Payment processed successfully"
}
```

**Key observations**:
- Status code: `201 Created`
- Header `X-Idempotency-Replayed` is absent or `false`
- A new `paymentId` is generated
- `processedAt` timestamp is recent

### Test 2: Duplicate Request (Cached)

Send the exact same request again with the same `Idempotency-Key`:

```bash
curl -X POST http://localhost:8080/api/payments \
  -H "Idempotency-Key: 550e8400-e29b-41d4-a716-446655440000" \
  -H "Content-Type: application/json" \
  -d '{
    "amount": 100.00,
    "currency": "USD",
    "description": "Order #123",
    "orderId": "order_456"
  }' | python3 -m json.tool
```

**Expected Response (Same as before)**:
```json
{
  "paymentId": "pay_a1b2c3d4e5f6",
  "status": "SUCCESS",
  "amount": 100.00,
  "currency": "USD",
  "description": "Order #123",
  "orderId": "order_456",
  "processedAt": "2026-02-14T23:50:00",
  "message": "Payment processed successfully"
}
```

**Key observations**:
- Status code: `200 OK` (same as first request)
- Header `X-Idempotency-Replayed: true` indicates cached response
- **Same `paymentId`** as first request
- **Same `processedAt`** timestamp
- No processing delay (response is immediate)

### Test 3: Different Idempotency Key

Use a different key and notice a new payment is created:

```bash
curl -X POST http://localhost:8080/api/payments \
  -H "Idempotency-Key: 660e8400-e29b-41d4-a716-446655440111" \
  -H "Content-Type: application/json" \
  -d '{
    "amount": 100.00,
    "currency": "USD",
    "description": "Order #123",
    "orderId": "order_456"
  }' | python3 -m json.tool
```

**Key observations**:
- `paymentId` is **different**
- `processedAt` is **newer**
- This is a fresh request, not cached

### Test 4: Missing Idempotency Key

```bash
curl -X POST http://localhost:8080/api/payments \
  -H "Content-Type: application/json" \
  -d '{
    "amount": 100.00,
    "currency": "USD",
    "description": "Order #123",
    "orderId": "order_456"
  }'
```

**Expected Response (400 Bad Request)**:
```json
{"error": "Missing required header: Idempotency-Key"}
```

### Test 5: Update Payment (PUT with Idempotency)

```bash
curl -X PUT http://localhost:8080/api/payments/pay_a1b2c3d4e5f6 \
  -H "Idempotency-Key: 770e8400-e29b-41d4-a716-446655440222" \
  -H "Content-Type: application/json" \
  -d '{
    "amount": 150.00,
    "currency": "USD",
    "description": "Updated Order #123",
    "orderId": "order_456"
  }' | python3 -m json.tool
```

Duplicate the request with same key:

```bash
curl -X PUT http://localhost:8080/api/payments/pay_a1b2c3d4e5f6 \
  -H "Idempotency-Key: 770e8400-e29b-41d4-a716-446655440222" \
  -H "Content-Type: application/json" \
  -d '{
    "amount": 150.00,
    "currency": "USD",
    "description": "Updated Order #123",
    "orderId": "order_456"
  }' | python3 -m json.tool
```

Same behavior as POST - cached response returned.

### Test 6: GET Request (No Idempotency Needed)

```bash
curl -X GET http://localhost:8080/api/payments/pay_a1b2c3d4e5f6
```

Note: GET requests don't need idempotency keys (they're inherently safe).

## Using curl from a File

Create `payment_requests.sh`:

```bash
#!/bin/bash

KEY=$(python3 -c "import uuid; print(uuid.uuid4())")
echo "Using Idempotency-Key: $KEY"

echo -e "\n=== First Request (Fresh) ==="
curl -X POST http://localhost:8080/api/payments \
  -H "Idempotency-Key: $KEY" \
  -H "Content-Type: application/json" \
  -d '{
    "amount": 100.00,
    "currency": "USD",
    "description": "Order #123",
    "orderId": "order_456"
  }' -i

echo -e "\n\n=== Duplicate Request (Cached) ==="
curl -X POST http://localhost:8080/api/payments \
  -H "Idempotency-Key: $KEY" \
  -H "Content-Type: application/json" \
  -d '{
    "amount": 100.00,
    "currency": "USD",
    "description": "Order #123",
    "orderId": "order_456"
  }' -i
```

Run it:

```bash
chmod +x payment_requests.sh
./payment_requests.sh
```

## Monitoring the Application

### View Logs

Spring Boot logs are printed to console. Watch for:

```
DEBUG com.example.idempotency.interceptor.IdempotencyInterceptor - 
  Stored idempotency result for key: 550e8400-e29b-41d4-a716-446655440000

DEBUG com.example.idempotency.service.IdempotencyService - 
  Returning cached response for idempotency key: 550e8400-e29b-41d4-a716-446655440000
```

### H2 Database Console

Access the H2 console at: `http://localhost:8080/h2-console`

- JDBC URL: `jdbc:h2:mem:idempotencydb`
- Username: `sa`
- Password: (leave empty)

**Query the idempotency_records table**:

```sql
SELECT * FROM idempotency_records;
```

You'll see cached responses stored with their expiration times.

## Common Issues

### Port Already in Use

If port 8080 is already in use:

```bash
mvn spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=dev --server.port=9000"
```

Then use `localhost:9000` in your requests.

### Build Fails

Ensure you have Java 17+:

```bash
java -version
```

If not, install or set `JAVA_HOME`:

```bash
export JAVA_HOME=/path/to/java17
mvn clean package
```

### Dependencies Won't Download

Check your internet connection and Maven settings:

```bash
mvn clean install -U
```

The `-U` flag forces Maven to update snapshots.

## File Structure

```
folder_1771109255_10625/
├── pom.xml                              # Maven configuration
├── IdempotencyDemoApplication.java      # Main Spring Boot class
│
├── idempotency/                         # Core idempotency implementation
│   ├── annotation/IdempotencyKey.java
│   ├── entity/IdempotencyRecord.java
│   ├── repository/IdempotencyRepository.java
│   ├── service/IdempotencyService.java
│   ├── interceptor/
│   │   ├── IdempotencyInterceptor.java
│   │   ├── IdempotencyFilter.java
│   │   └── CachedResponseWrapper.java
│   ├── config/IdempotencyConfig.java
│   └── scheduler/IdempotencyCleanupScheduler.java
│
├── payment/                             # Example payment service
│   ├── controller/
│   │   ├── PaymentController.java
│   │   └── HealthController.java
│   ├── service/PaymentService.java
│   └── dto/
│       ├── PaymentRequest.java
│       └── PaymentResponseDTO.java
│
├── application-dev.properties           # Development configuration
├── db/migration/
│   └── V1__Create_Idempotency_Table_H2.sql  # Database schema
│
├── README.md                            # Overview and features
├── IDEMPOTENCY_GUIDE.md                 # Detailed documentation
└── RUNNING.md                           # This file
```

## Next Steps

1. **Load Testing**: Use Apache JMeter or `wrk` to test idempotency under load
2. **Production Deployment**: Switch to PostgreSQL, adjust TTL values
3. **Monitoring**: Add Prometheus metrics, APM agent
4. **Testing**: Add integration tests using MockMvc
5. **Documentation**: Update API docs with idempotency key requirements

## Example: Load Testing with wrk

Generate load with 4 concurrent connections:

```bash
# Create Lua script: test_idempotency.lua
wrk.method = "POST"
wrk.body = '{"amount": 100.00, "currency": "USD", "description": "Test", "orderId": "123"}'
wrk.headers["Content-Type"] = "application/json"
wrk.headers["Idempotency-Key"] = "550e8400-e29b-41d4-a716-446655440000"

wrk -t4 -c4 -d30s -s test_idempotency.lua http://localhost:8080/api/payments
```

## References

- Spring Boot Documentation: https://spring.io/projects/spring-boot
- Flyway Migrations: https://flywaydb.org/
- H2 Database: https://www.h2database.com/
- Idempotency Best Practices: See IDEMPOTENCY_GUIDE.md
