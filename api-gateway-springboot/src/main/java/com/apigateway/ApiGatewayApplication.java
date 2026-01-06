package com.apigateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class ApiGatewayApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(ApiGatewayApplication.class, args);
        System.out.println("\n🚀 API Gateway is running on http://localhost:8080");
        System.out.println("📚 API Documentation: http://localhost:8080/api/docs\n");
    }
}


