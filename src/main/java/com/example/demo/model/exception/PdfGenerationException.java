package com.example.demo.model.exception;

// It MUST extend RuntimeException
public class PdfGenerationException extends RuntimeException { 
    
    public PdfGenerationException(String message, Throwable cause) {
        super(message, cause);
    }
    // You may also include the single-argument constructor if needed
    public PdfGenerationException(String message) {
        super(message);
    }
}