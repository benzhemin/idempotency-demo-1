#!/bin/bash

# Start the Idempotency Demo Application
# Usage: ./start-app.sh [port]

PORT=${1:-8080}

echo "====================================="
echo "  Idempotency Demo Application"
echo "====================================="
echo ""

# Check if JAR exists
if [ -f "build/libs/idempotency-demo-1.0.0.jar" ]; then
    echo "Using Gradle build: build/libs/idempotency-demo-1.0.0.jar"
    JAR_PATH="build/libs/idempotency-demo-1.0.0.jar"
elif [ -f "target/idempotency-demo-1.0.0.jar" ]; then
    echo "Using Maven build: target/idempotency-demo-1.0.0.jar"
    JAR_PATH="target/idempotency-demo-1.0.0.jar"
else
    echo "ERROR: No built JAR found!"
    echo "Please build the project first:"
    echo "  For Gradle: ./gradlew clean build -x test"
    echo "  For Maven:  mvn clean package -DskipTests"
    exit 1
fi

echo "Starting application on port $PORT..."
echo ""

java -jar "$JAR_PATH" --spring.profiles.active=dev --server.port=$PORT

