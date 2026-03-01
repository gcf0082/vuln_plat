package com.vulnplanet.exception;

public class ResourceNotFoundException extends BusinessException {
    public ResourceNotFoundException(String message) {
        super(404, message);
    }
    
    public ResourceNotFoundException(int code, String message) {
        super(code, message);
    }
}
