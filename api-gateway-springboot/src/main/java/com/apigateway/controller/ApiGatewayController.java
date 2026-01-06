package com.apigateway.controller;

import com.apigateway.adapter.AdapterFactory;
import com.apigateway.adapter.ServiceAdapter;
import com.apigateway.model.*;
import com.apigateway.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/gateway")
public class ApiGatewayController {
    
    @Autowired
    private AuthService authService;
    
    @Autowired
    private ProductService productService;
    
    @Autowired
    private LambdaService lambdaService;
    
    @Autowired
    private AdapterFactory adapterFactory;
    
    /**
     * Authentication endpoint
     * POST /api/gateway/auth
     */
    @PostMapping("/auth")
    public ResponseEntity<UnifiedResponse> authenticate(@RequestBody Map<String, String> request) {
        String username = request.get("username");
        String password = request.get("password");
        
        // Call auth service
        AuthServiceResponse authResponse = authService.authenticate(username, password);
        
        // Adapt response using Adapter Pattern
        ServiceAdapter adapter = adapterFactory.getAdapter("AUTH");
        UnifiedResponse response = adapter.adaptRequest(authResponse);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Product endpoint
     * GET /api/gateway/product/{productId}
     */
    @GetMapping("/product/{productId}")
    public ResponseEntity<UnifiedResponse> getProduct(@PathVariable String productId) {
        // Call product service
        ProductServiceResponse productResponse = productService.getProduct(productId);
        
        // Adapt response
        ServiceAdapter adapter = adapterFactory.getAdapter("PRODUCT");
        UnifiedResponse response = adapter.adaptRequest(productResponse);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Lambda endpoint
     * POST /api/gateway/lambda
     */
    @PostMapping("/lambda")
    public ResponseEntity<UnifiedResponse> invokeLambda(@RequestBody Map<String, Object> request) {
        String functionName = (String) request.get("functionName");
        Object payload = request.get("payload");
        
        // Call lambda service
        LambdaServiceResponse lambdaResponse = lambdaService.invokeLambda(functionName, payload);
        
        // Adapt response
        ServiceAdapter adapter = adapterFactory.getAdapter("LAMBDA");
        UnifiedResponse response = adapter.adaptRequest(lambdaResponse);
        
        return ResponseEntity.ok(response);
    }
}


