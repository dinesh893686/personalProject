package com.apigateway.model;

public class UnifiedResponse {
    private String status;
    private Object data;
    private int statusCode;
    private String serviceType;
    
    public UnifiedResponse(String status, Object data, int statusCode) {
        this.status = status;
        this.data = data;
        this.statusCode = statusCode;
    }
    
    public UnifiedResponse(String status, Object data, int statusCode, String serviceType) {
        this.status = status;
        this.data = data;
        this.statusCode = statusCode;
        this.serviceType = serviceType;
    }
    
    // Getters and Setters
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public Object getData() {
        return data;
    }
    
    public void setData(Object data) {
        this.data = data;
    }
    
    public int getStatusCode() {
        return statusCode;
    }
    
    public void setStatusCode(int statusCode) {
        this.statusCode = statusCode;
    }
    
    public String getServiceType() {
        return serviceType;
    }
    
    public void setServiceType(String serviceType) {
        this.serviceType = serviceType;
    }
}


