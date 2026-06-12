package com.shotly.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserRequestDTO {

    @NotBlank(message = "Name should not be empty")
    @Size(min=3,max=20,message = "Name length must between 3 and 20")
    private String name;

    @NotBlank(message = "Email should not be empty")
    @Email
    private String email;

    @NotBlank(message = "Password should not be empty")
    private String password;
}
