# Quick Start - Idempotency Demo (2 Minutes)

## Build & Run in One Command

```bash
cd /Users/sam/temp/empty/null/folder_1771109255_10625

# Option 1: Using Gradle (recommended)
./gradlew bootRun --args='--spring.profiles.active=dev'

# Option 2: Build then run
./gradlew clean build -x test && java -jar build/libs/idempotency-demo-1.0.0.jar --spring.profiles.active=dev

# Option 3: Using startup script
chmod +x start-app.sh && ./start-app.sh 8080
```

## Test the App (In Another Terminal)

```bash
# Check if app is running
curl http://localhost:8080/health

# Test idempotency
KEY=$(python3 -c "import uuid; print(uuid.uuid4())")

# First request (fresh, takes ~500ms)
curl -X POST http://localhost:8080/api/payments \
  -H "Idempotency-Key: $KEY" \
  -H "Content-Type: application/json" \
  -d '{"amount": 100.00, "currency": "USD", "description": "Test", "orderId": "order1"}'

# Second request (cached, instant)
curl -X POST http://localhost:8080/api/payments \
  -H "Idempotency-Key: $KEY" \
  -H "Content-Type: application/json" \
  -d '{"amount": 100.00, "currency": "USD", "description": "Test", "orderId": "order1"}'

# Notice: Same paymentId, same timestamp, instant response!
```

## What You'll See

**First request** (fresh):
```json
{
  "paymentId": "pay_a1b2c3d4e5f6",
  "status": "SUCCESS",
  "amount": 100.00,
  "processedAt": "2026-02-15T08:00:00",
  "message": "Payment processed successfully"
}
```

**Second request** (cached):
- **Same paymentId** ✓
- **Same processedAt** ✓
- **Instant response** (no 500ms delay) ✓
- **Header: X-Idempotency-Replayed: true** ✓

## Project Files

- **16 Java classes** - Complete idempotency framework
- **4 Gradle files** - Modern build system
- **3 config files** - Development + Production
- **5 documentation** - From overview to detailed guides

## Key Features Demonstrated

✅ Idempotent POST endpoints  
✅ Response caching  
✅ Automatic expiration (TTL)  
✅ Database persistence (H2)  
✅ Flyway migrations  
✅ Best practices  

## Gradle Commands

```bash
./gradlew clean build -x test    # Build
./gradlew bootRun                # Run
./gradlew bootJar                # Create JAR
./gradlew clean                  # Clean
./gradlew test                   # Run tests
```

## Troubleshooting

**Port in use?**
```bash
./gradlew bootRun --args='--server.port=9000'
```

**Build fails?**
```bash
./gradlew clean --no-build-cache
./gradlew build -x test --refresh-dependencies
```

**Java version?**
```bash
java -version  # Must be 17+
```

## Next: Read More

- **GRADLE_RUNNING.md** - Full Gradle guide
- **IDEMPOTENCY_GUIDE.md** - Deep dive on idempotency
- **DEMO_SUMMARY.md** - Complete project overview
