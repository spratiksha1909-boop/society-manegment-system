package com.example.demo.model.exception;

// It MUST extend RuntimeException to be an unchecked exception
public class ResourceNotFoundException extends RuntimeException { 
    
    // Constructor 1: Takes only a message
    public ResourceNotFoundException(String message) {
        super(message);
    }
    
    // Constructor 2 (optional, but good practice): Takes message and a cause
    public ResourceNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}