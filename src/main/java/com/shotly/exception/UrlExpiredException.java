package com.shotly.exception;

public class UrlExpiredException extends RuntimeException {
    public UrlExpiredException(String shortCode) {
        super("URL with code " + shortCode + " has expired");
    }
}