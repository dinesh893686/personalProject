package com.apigateway.adapter;

import com.apigateway.model.ProductServiceResponse;
import com.apigateway.model.UnifiedResponse;
import org.springframework.stereotype.Component;

@Component
public class ProductServiceAdapter implements ServiceAdapter {
    
    @Override
    public UnifiedResponse adaptRequest(Object request) {
        ProductServiceResponse productResponse = (ProductServiceResponse) request;
        return new UnifiedResponse("success", productResponse, 200, "PRODUCT");
    }
}



