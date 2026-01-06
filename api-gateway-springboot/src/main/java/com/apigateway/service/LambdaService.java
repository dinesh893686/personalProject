package com.apigateway.service;

import com.apigateway.model.LambdaServiceResponse;
import org.springframework.stereotype.Service;

@Service
public class LambdaService {
    
    public LambdaServiceResponse invokeLambda(String functionName, Object payload) {
        System.out.println("⚡ LambdaService: Invoking function: " + functionName);
        System.out.println("   Payload: " + payload);
        
        // Simulate cold start delay
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        return new LambdaServiceResponse(
            payload,
            200,
            "Function '" + functionName + "' executed successfully"
        );
    }
}



