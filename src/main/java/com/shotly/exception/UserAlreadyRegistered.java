package com.shotly.exception;

public class UserAlreadyRegistered extends RuntimeException {
    public UserAlreadyRegistered(String username) {
        super("User already registered with " + username);
    }
}