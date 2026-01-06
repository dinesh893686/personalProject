package com.apigateway.adapter;

import com.apigateway.model.LambdaServiceResponse;
import com.apigateway.model.UnifiedResponse;
import org.springframework.stereotype.Component;

@Component
public class LambdaServiceAdapter implements ServiceAdapter {
    
    @Override
    public UnifiedResponse adaptRequest(Object request) {
        LambdaServiceResponse lambdaResponse = (LambdaServiceResponse) request;
        return new UnifiedResponse("success", lambdaResponse, 200, "LAMBDA");
    }
}


