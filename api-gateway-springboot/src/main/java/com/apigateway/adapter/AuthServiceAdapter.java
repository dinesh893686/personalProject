package com.apigateway.adapter;

import com.apigateway.model.AuthServiceResponse;
import com.apigateway.model.UnifiedResponse;
import org.springframework.stereotype.Component;

@Component
public class AuthServiceAdapter implements ServiceAdapter {
    
    @Override
    public UnifiedResponse adaptRequest(Object request) {
        AuthServiceResponse authResponse = (AuthServiceResponse) request;
        return new UnifiedResponse("success", authResponse, 200, "AUTH");
    }
}



