# API Gateway with Spring Boot

## Overview
A production-ready API Gateway implementing:
- **Adapter Pattern** for normalizing different service responses
- **Factory Pattern** for creating appropriate adapters
- **Redis-based Rate Limiting** (5 requests per 10 seconds)
- **REST API endpoints** for authentication, product, and lambda services

## Prerequisites
1. **Java 17+**
2. **Maven 3.6+**
3. **Redis Server** running on localhost:6379

## Setup

### 1. Install Redis
```bash
# Mac
brew install redis
brew services start redis

# Verify Redis is running
redis-cli ping  # Should return PONG
```

### 2. Build the Project
```bash
cd api-gateway-springboot
mvn clean install
```

### 3. Run the Application
```bash
mvn spring-boot:run
```

Server will start on: http://localhost:8080

## API Endpoints

### 1. Authentication
```bash
curl -X POST http://localhost:8080/api/gateway/auth \
  -H "Content-Type: application/json" \
  -d '{"username":"john","password":"pass123"}'
```

**Response:**
```json
{
  "status": "success",
  "statusCode": 200,
  "serviceType": "AUTH",
  "data": {
    "userId": "user-john",
    "authToken": "token-1234567890",
    "expiresIn": 3600
  }
}
```

### 2. Get Product
```bash
curl http://localhost:8080/api/gateway/product/PROD-123
```

**Response:**
```json
{
  "status": "success",
  "statusCode": 200,
  "serviceType": "PRODUCT",
  "data": {
    "productId": "PROD-123",
    "productName": "Product-PROD-123",
    "price": 99.99
  }
}
```

### 3. Invoke Lambda Function
```bash
curl -X POST http://localhost:8080/api/gateway/lambda \
  -H "Content-Type: application/json" \
  -d '{"functionName":"processOrder","payload":"order-456"}'
```

**Response:**
```json
{
  "status": "success",
  "statusCode": 200,
  "serviceType": "LAMBDA",
  "data": {
    "data": "order-456",
    "statusCode": 200,
    "message": "Function 'processOrder' executed successfully"
  }
}
```

### 4. Check Rate Limit Status
```bash
curl http://localhost:8080/api/gateway/rate-limit/john
```

**Response:**
```json
{
  "userId": "john",
  "remaining": 3,
  "resetIn": "8 seconds"
}
```

### 5. API Documentation
```bash
curl http://localhost:8080/api/docs
```

## Test Rate Limiting

Run this bash script to test rate limiting:

```bash
#!/bin/bash
echo "Testing Rate Limiting (5 requests allowed per 10 seconds)"
echo "=========================================================="

for i in {1..7}; do
  echo "\nRequest #$i:"
  curl -X POST http://localhost:8080/api/gateway/auth \
    -H "Content-Type: application/json" \
    -d '{"username":"testuser","password":"pass123"}' \
    -w "\nHTTP Status: %{http_code}\n"
  sleep 1
done
```

Expected output:
- Requests 1-5: HTTP 200 (Success)
- Requests 6-7: HTTP 429 (Rate Limited)

## Configuration

Edit `src/main/resources/application.properties`:

```properties
# Change server port
server.port=8080

# Redis configuration
spring.data.redis.host=localhost
spring.data.redis.port=6379

# Rate limiting
rate.limit.max-requests=5
rate.limit.window-seconds=10
```

## Architecture

### Design Patterns Used

1. **Adapter Pattern**
   - `ServiceAdapter` interface
   - `AuthServiceAdapter`, `ProductServiceAdapter`, `LambdaServiceAdapter`
   - Normalizes different service responses into `UnifiedResponse`

2. **Factory Pattern**
   - `AdapterFactory` creates appropriate adapter based on service type
   - Centralized adapter creation logic

3. **Dependency Injection (Spring)**
   - Services and adapters are Spring beans
   - Automatic dependency management

### Project Structure
```
src/main/java/com/apigateway/
├── ApiGatewayApplication.java    # Main application
├── controller/
│   ├── ApiGatewayController.java # REST endpoints
│   └── DocsController.java       # API documentation
├── service/
│   ├── AuthService.java
│   ├── ProductService.java
│   ├── LambdaService.java
│   └── RedisRateLimiter.java     # Rate limiting logic
├── adapter/
│   ├── ServiceAdapter.java       # Adapter interface
│   ├── AuthServiceAdapter.java
│   ├── ProductServiceAdapter.java
│   ├── LambdaServiceAdapter.java
│   └── AdapterFactory.java       # Factory pattern
├── model/
│   ├── UnifiedResponse.java
│   ├── AuthServiceResponse.java
│   ├── ProductServiceResponse.java
│   └── LambdaServiceResponse.java
└── config/
    └── RedisConfig.java          # Redis configuration
```

## Monitor Redis in Real-Time

Open another terminal and run:
```bash
redis-cli MONITOR
```

You'll see live Redis commands as requests come in!

## Stop the Application

Press `Ctrl+C` in the terminal running the application.

## Troubleshooting

### Redis Connection Error
```
Error: Unable to connect to Redis
```
**Solution:** Make sure Redis is running: `redis-server`

### Port Already in Use
```
Error: Port 8080 is already in use
```
**Solution:** Change port in `application.properties`: `server.port=8081`

## Next Steps

- Add authentication with JWT
- Add database integration
- Add request logging to file/database
- Add Swagger UI for API documentation
- Deploy to cloud (AWS, Azure, GCP)























