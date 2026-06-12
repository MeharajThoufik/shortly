package com.shotly.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class ShortUrlRequestDTO {

    @NotBlank(message = "Url should not be empty")
    private String longUrl;

    private LocalDateTime expiresAt;
}
