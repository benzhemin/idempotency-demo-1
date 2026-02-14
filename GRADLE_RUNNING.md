# Running the Idempotency Demo Application (Gradle)

This guide covers building and running the production-ready idempotency demo application using Gradle.

## Quick Start

### 1. Prerequisites

- Java 17 or higher
- Gradle 8.0 or higher (or use the included Gradle wrapper)

### 2. Build the Application

```bash
cd /Users/sam/temp/empty/null/folder_1771109255_10625

# Using Gradle wrapper (recommended)
./gradlew clean build -x test

# Or using system Gradle
gradle clean build -x test
```

The build will:
- Download dependencies
- Compile the source code
- Run Flyway database migrations
- Package the application as a JAR

Output JAR location: `build/libs/idempotency-demo-1.0.0.jar`

### 3. Run the Application

Option A: Using Gradle
```bash
./gradlew bootRun --args='--spring.profiles.active=dev'
```

Option B: Run the compiled JAR directly
```bash
java -jar build/libs/idempotency-demo-1.0.0.jar --spring.profiles.active=dev
```

Option C: Using the startup script
```bash
chmod +x start-app.sh
./start-app.sh 8080
```

You should see output like:
```
Started IdempotencyDemoApplication in 5.234 seconds
```

### 4. Verify the Application is Running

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
KEY="550e8400-e29b-41d4-a716-446655440000"

curl -X POST http://localhost:8080/api/payments \
  -H "Idempotency-Key: $KEY" \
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
  "processedAt": "2026-02-15T07:54:00",
  "message": "Payment processed successfully"
}
```

### Test 2: Duplicate Request (Cached Response)

Send the same request again with the **same Idempotency-Key**:

```bash
curl -X POST http://localhost:8080/api/payments \
  -H "Idempotency-Key: $KEY" \
  -H "Content-Type: application/json" \
  -d '{
    "amount": 100.00,
    "currency": "USD",
    "description": "Order #123",
    "orderId": "order_456"
  }' | python3 -m json.tool
```

**Expected Behavior**:
- **Same response** as the first request
- **Same `paymentId`** - proves it's cached
- **Same `processedAt`** timestamp
- Response header: `X-Idempotency-Replayed: true`
- Response is instant (no 500ms processing delay)

### Test 3: Different Key = New Processing

```bash
KEY2="660e8400-e29b-41d4-a716-446655440111"

curl -X POST http://localhost:8080/api/payments \
  -H "Idempotency-Key: $KEY2" \
  -H "Content-Type: application/json" \
  -d '{
    "amount": 100.00,
    "currency": "USD",
    "description": "Order #123",
    "orderId": "order_456"
  }' | python3 -m json.tool
```

**Expected Result**:
- **Different `paymentId`**
- **New `processedAt`** timestamp
- Fresh processing (takes 500ms)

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

## Gradle Wrapper Setup

The project includes a Gradle wrapper for easy distribution. The wrapper scripts automatically download the correct Gradle version.

**Files**:
- `gradlew` - Unix/macOS wrapper script
- `gradlew.bat` - Windows batch wrapper script
- `gradle/wrapper/gradle-wrapper.properties` - Configuration
- `gradle/wrapper/gradle-wrapper.jar` - Bootstrap JAR (auto-downloaded)

**To initialize wrapper from scratch** (if needed):
```bash
gradle wrapper --gradle-version 8.5
```

## Gradle Tasks

View all available tasks:
```bash
./gradlew tasks
```

Common tasks:
```bash
./gradlew clean              # Clean build directory
./gradlew build              # Build the project
./gradlew test               # Run tests
./gradlew bootRun            # Run the application
./gradlew bootJar            # Create executable JAR
./gradlew dependencies       # Show dependency tree
./gradlew help               # Gradle help
```

## Project Structure

```
folder_1771109255_10625/
├── build.gradle                         # Gradle configuration
├── gradle.properties                    # Gradle properties
├── settings.gradle                      # Gradle settings
├── gradlew                              # Gradle wrapper (Unix/macOS)
├── gradlew.bat                          # Gradle wrapper (Windows)
│
├── gradle/wrapper/
│   ├── gradle-wrapper.jar               # Bootstrap JAR (auto-downloaded)
│   └── gradle-wrapper.properties        # Wrapper configuration
│
├── src/main/java/com/example/
│   ├── IdempotencyDemoApplication.java  # Main class
│   ├── idempotency/                     # Core implementation
│   │   ├── annotation/Idempotent.java
│   │   ├── entity/IdempotencyRecord.java
│   │   ├── repository/IdempotencyRepository.java
│   │   ├── service/IdempotencyService.java
│   │   ├── interceptor/
│   │   ├── config/IdempotencyConfig.java
│   │   └── scheduler/IdempotencyCleanupScheduler.java
│   │
│   └── payment/                         # Example payment service
│       ├── controller/
│       ├── service/PaymentService.java
│       └── dto/
│
├── src/main/resources/
│   ├── application-dev.properties       # Development config (H2)
│   ├── application.properties           # Production config
│   └── db/migration/
│       └── V1__Create_Idempotency_Table_H2.sql
│
├── build/                               # Build output
│   └── libs/
│       └── idempotency-demo-1.0.0.jar
│
├── README.md                            # Overview
├── RUNNING.md                           # Original Maven instructions
├── IDEMPOTENCY_GUIDE.md                 # Detailed guide
└── GRADLE_RUNNING.md                    # This file
```

## Troubleshooting

### Gradle command not found

If `gradle` is not installed, use the wrapper:
```bash
./gradlew instead of gradle
```

### Port Already in Use

Run on a different port:
```bash
./gradlew bootRun --args='--spring.profiles.active=dev --server.port=9000'
```

### Java version mismatch

Check your Java version:
```bash
java -version
```

Should be 17 or higher. Set `JAVA_HOME` if needed:
```bash
export JAVA_HOME=/path/to/java17
```

### Gradle cache issues

Clear the Gradle cache:
```bash
./gradlew clean --no-build-cache
```

### Dependency download issues

Force refresh dependencies:
```bash
./gradlew build --refresh-dependencies
```

## CI/CD Integration

The Gradle wrapper makes CI/CD integration simple - no need to install Gradle separately.

**Example GitHub Actions**:
```yaml
name: Build with Gradle
on: [push]
jobs:
  build:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v3
      - uses: actions/setup-java@v3
        with:
          java-version: '17'
      - run: ./gradlew build -x test
```

## Performance Tips

Enable Gradle daemon (faster builds):
```bash
./gradlew --daemon build
```

Parallel builds:
```bash
./gradlew --parallel build
```

Build cache (reuse build results):
```bash
./gradlew --build-cache build
```

## Migration from Maven

If migrating from Maven:

1. **Dependencies** in `build.gradle` match `pom.xml`
2. **Source structure** remains the same (`src/main/java`, `src/main/resources`)
3. **Build output** is in `build/libs/` instead of `target/`
4. **Profiles** work similarly (dev profile uses H2 database)

## References

- Gradle Documentation: https://docs.gradle.org/
- Spring Boot Gradle Plugin: https://docs.spring.io/spring-boot/docs/current/gradle-plugin/
- Gradle Wrapper: https://docs.gradle.org/current/userguide/gradle_wrapper.html
