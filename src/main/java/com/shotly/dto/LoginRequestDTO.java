package com.shotly.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public class LoginRequestDTO {
    @NotBlank
    @Email
    private String email;

    @NotBlank
    private String password;
    // getters, setters

    public @NotBlank @Email String getEmail() {
        return email;
    }

    public LoginRequestDTO setEmail(@NotBlank @Email String email) {
        this.email = email;
        return this;
    }

    public @NotBlank String getPassword() {
        return password;
    }

    public LoginRequestDTO setPassword(@NotBlank String password) {
        this.password = password;
        return this;
    }
}