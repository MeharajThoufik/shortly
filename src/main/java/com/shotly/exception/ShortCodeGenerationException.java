package com.shotly.exception;

public class ShortCodeGenerationException extends RuntimeException {
    public ShortCodeGenerationException() {
        super("Unable to generate short code, please try again");
    }
}