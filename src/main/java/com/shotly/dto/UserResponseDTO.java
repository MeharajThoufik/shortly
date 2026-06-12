package com.shotly.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Setter
@Getter
public class UserResponseDTO {

    private Long id;
    private String name;
    private String email;
}
