package com.apigateway.service;

import com.apigateway.model.AuthServiceResponse;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    
    public AuthServiceResponse authenticate(String username, String password) {
        System.out.println("🔐 AuthService: Authenticating user: " + username);
        
        // Mock authentication logic
        String userId = "user-" + username;
        String token = "token-" + System.currentTimeMillis();
        long expiresIn = 3600; // 1 hour
        
        return new AuthServiceResponse(userId, token, expiresIn);
    }
}


