package com.shotly.exception;

public class UrlNotFoundException extends RuntimeException{
    public  UrlNotFoundException(String shortCode) {
        super("User not found with id: " + shortCode);
    }
}
