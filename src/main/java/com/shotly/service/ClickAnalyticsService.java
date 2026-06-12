package com.shotly.service;

import com.shotly.entity.Click;
import com.shotly.entity.Url;
import com.shotly.repository.ClickRepository;
import com.shotly.repository.UrlRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.concurrent.CompletableFuture;

@Service
@Slf4j
public class ClickAnalyticsService {

    private final ClickRepository clickRepository;
    private final UrlRepository urlRepository;

    public ClickAnalyticsService(ClickRepository clickRepository,
                                 UrlRepository urlRepository) {
        this.clickRepository = clickRepository;
        this.urlRepository = urlRepository;
    }

    @Async("analyticsExecutor")
    public CompletableFuture<Void> recordClick(String shortCode,
                                               String ipAddress) {
        try {
            Url url = urlRepository.findByShortCode(shortCode)
                    .orElse(null);

            if (url == null) {
                log.warn("URL not found for analytics. shortCode={}", shortCode);
                return CompletableFuture.completedFuture(null);
            }

            Click click = new Click();
            click.setUrl(url);
            click.setClickedAt(LocalDateTime.now());
            click.setIpAddress(ipAddress);
            clickRepository.save(click);

            log.info("Click recorded. shortCode={}", shortCode);
//            log.info("thread={}", Thread.currentThread().getName());

        } catch (Exception e) {
            log.error("Failed to record click. shortCode={}, error={}",
                    shortCode, e.getMessage());
            // swallow exception — analytics failure should NEVER affect redirect
        }

        return CompletableFuture.completedFuture(null);
    }
}