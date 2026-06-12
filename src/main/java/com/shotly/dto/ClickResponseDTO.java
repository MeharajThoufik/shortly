package com.shotly.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class ClickResponseDTO {
    private String longUrl;
    private String shortCode;
    private LocalDateTime clickedAt;
    private String ipAddress;
}
