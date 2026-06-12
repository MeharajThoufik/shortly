package com.shotly.controller;

import com.shotly.dto.ClickResponseDTO;
import com.shotly.dto.ShortUrlRequestDTO;
import com.shotly.dto.UrlResponseDTO;
import com.shotly.service.UrlService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
public class UrlController {
    private UrlService urlService;

    public UrlController(UrlService urlService) {
        this.urlService = urlService;
    }

    @PostMapping("/urls")
    public ResponseEntity<String> createShortUrl(@Valid @RequestBody ShortUrlRequestDTO shortUrlRequestDTO,
                                                 @AuthenticationPrincipal UserDetails userDetails) {
        String email = userDetails.getUsername();
        return ResponseEntity.ok(urlService.createShortUrl(shortUrlRequestDTO,email));
    }

    @GetMapping("/{shortCode}")
    public ResponseEntity<Void> redirect(
            @PathVariable String shortCode,
            HttpServletRequest request) {

        String longUrl = urlService.getLongUrl(shortCode, request);
        return ResponseEntity.status(HttpStatus.FOUND)
                .location(URI.create(longUrl))
                .build();
    }

    @GetMapping("/urls/user")
    public ResponseEntity<List<UrlResponseDTO>> getUserUrls(@AuthenticationPrincipal UserDetails userDetails){
        return ResponseEntity.ok(urlService.getUserUrl(userDetails.getUsername()));
    }

    @GetMapping("/analytics/{shortCode}")
    public ResponseEntity<List<ClickResponseDTO>> getAnalytics(@PathVariable("shortCode") String shortCode){
        return ResponseEntity.ok(urlService.getAnalytics(shortCode));
    }
}
