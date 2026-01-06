package com.apigateway.service;

import com.apigateway.model.ProductServiceResponse;
import org.springframework.stereotype.Service;

@Service
public class ProductService {
    
    public ProductServiceResponse getProduct(String productId) {
        System.out.println("📦 ProductService: Fetching product: " + productId);
        
        // Mock product data
        String productName = "Product-" + productId;
        double price = 99.99;
        
        return new ProductServiceResponse(productId, productName, price);
    }
}



