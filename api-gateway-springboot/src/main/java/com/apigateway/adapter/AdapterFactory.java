package com.apigateway.adapter;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class AdapterFactory {
    
    @Autowired
    private AuthServiceAdapter authServiceAdapter;
    
    @Autowired
    private ProductServiceAdapter productServiceAdapter;
    
    @Autowired
    private LambdaServiceAdapter lambdaServiceAdapter;
    
    public ServiceAdapter getAdapter(String serviceType) {
        switch (serviceType) {
            case "AUTH":
                return authServiceAdapter;
            case "PRODUCT":
                return productServiceAdapter;
            case "LAMBDA":
                return lambdaServiceAdapter;
            default:
                throw new IllegalArgumentException("Unknown service type: " + serviceType);
        }
    }
}



