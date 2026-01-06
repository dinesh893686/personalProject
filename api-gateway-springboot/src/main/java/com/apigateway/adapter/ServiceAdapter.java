package com.apigateway.adapter;

import com.apigateway.model.UnifiedResponse;

public interface ServiceAdapter {
    UnifiedResponse adaptRequest(Object request);
}



