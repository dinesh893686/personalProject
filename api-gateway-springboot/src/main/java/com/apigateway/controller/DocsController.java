package com.apigateway.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class DocsController {
    
    @GetMapping("/docs")
    public Map<String, Object> getApiDocs() {
        return Map.of(
            "title", "API Gateway Documentation",
            "version", "1.0.0",
            "description", "API Gateway using Adapter Pattern with Redis Rate Limiting",
            "endpoints", Map.of(
                "POST /api/gateway/auth", Map.of(
                    "description", "Authenticate user",
                    "body", Map.of("username", "string", "password", "string"),
                    "rateLimit", "5 requests per 10 seconds"
                ),
                "GET /api/gateway/product/{productId}", Map.of(
                    "description", "Get product details",
                    "rateLimit", "5 requests per 10 seconds"
                ),
                "POST /api/gateway/lambda", Map.of(
                    "description", "Invoke Lambda function",
                    "body", Map.of("functionName", "string", "payload", "object"),
                    "rateLimit", "5 requests per 10 seconds"
                ),
                "GET /api/gateway/rate-limit/{userId}", Map.of(
                    "description", "Get rate limit info for user",
                    "rateLimit", "No limit"
                )
            ),
            "testCommands", Map.of(
                "auth", "curl -X POST http://localhost:8080/api/gateway/auth -H \"Content-Type: application/json\" -d '{\"username\":\"john\",\"password\":\"pass123\"}'",
                "product", "curl http://localhost:8080/api/gateway/product/PROD-123",
                "lambda", "curl -X POST http://localhost:8080/api/gateway/lambda -H \"Content-Type: application/json\" -d '{\"functionName\":\"processOrder\",\"payload\":\"order-123\"}'"
            )
        );
    }
}


