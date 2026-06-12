package com.shotly.service;

import com.shotly.dto.ClickResponseDTO;
import com.shotly.dto.ShortUrlRequestDTO;
import com.shotly.dto.UrlResponseDTO;
import com.shotly.entity.Click;
import com.shotly.entity.Url;
import com.shotly.entity.User;
import com.shotly.exception.ShortCodeGenerationException;
import com.shotly.exception.UrlExpiredException;
import com.shotly.exception.UrlNotFoundException;
import com.shotly.exception.UserNotFoundException;
import com.shotly.repository.ClickRepository;
import com.shotly.repository.UrlRepository;
import com.shotly.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Slf4j
@Service
public class UrlService {
    private static final String CHARACTERS =
            "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";

    private final UrlRepository urlRepository;
    private final UserRepository userRepository;
    private final ClickRepository clickRepository;
    private final ClickAnalyticsService clickAnalyticsService;
    private final RedisTemplate<String, String> redisTemplate;

    private static final String URL_CACHE_PREFIX = "url:";

    public UrlService(UrlRepository urlRepository, UserRepository userRepositor, ClickRepository clickRepository, ClickAnalyticsService clickAnalyticsService, RedisTemplate<String, String> redisTemplate) {
        this.urlRepository = urlRepository;
        this.clickRepository= clickRepository;
        this.userRepository = userRepositor;
        this.clickAnalyticsService = clickAnalyticsService;
        this.redisTemplate = redisTemplate;
    }

    public String createShortUrl(ShortUrlRequestDTO request, String email) {
        int attempts = 0;
        do{
        try{
            return attemptCreateShortUrl(request,email);
        }
        catch (DataIntegrityViolationException e){
            log.warn("Short code collision detected, retrying. attempt={}", attempts);
            attempts++;
        }} while (attempts < 5);
        throw new ShortCodeGenerationException();
    }

    @Transactional
    public String attemptCreateShortUrl(ShortUrlRequestDTO request, String email) {

        log.info("Creating short URL for user={}", email);

        Url url = new Url();
        url.setLongUrl(request.getLongUrl());
        url.setShortCode(generateShortCode());
        url.setUser(userRepository.findByEmail(email).orElseThrow(()-> new UserNotFoundException(email)));
        url.setCreatedAt(LocalDateTime.now());
        url.setExpiresAt(request.getExpiresAt());

        urlRepository.save(url);
        urlRepository.flush();

        log.info(
                "Short URL created. user={}, shortCode={}, expiresAt={}",
                email,
                url.getShortCode(),
                url.getExpiresAt()
        );

        return "http://localhost:8080/" + url.getShortCode();
    }

    public String getLongUrl(String shortCode, HttpServletRequest request) {
        log.info("Resolving shortCode={}", shortCode);

        // 1. Check Redis cache first
        String cached = redisTemplate.opsForValue().get(URL_CACHE_PREFIX + shortCode);
        if (cached != null) {
            log.info("Cache hit. shortCode={}", shortCode);
            clickAnalyticsService.recordClick(shortCode, request.getRemoteAddr());
            return cached;
        }

        // 2. Cache miss — hit DB
        log.info("Cache miss. shortCode={}", shortCode);
        Url url = urlRepository.findByShortCode(shortCode)
                .orElseThrow(() -> {
                    log.warn("Short code not found: {}", shortCode);
                    return new UrlNotFoundException(shortCode);
                });

        if (url.getExpiresAt() != null &&
                url.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new UrlExpiredException(shortCode);
        }

        // 3. Store in Redis for next time
        if (url.getExpiresAt() != null) {
            Duration ttl = Duration.between(LocalDateTime.now(), url.getExpiresAt());
            redisTemplate.opsForValue().set(URL_CACHE_PREFIX + shortCode, url.getLongUrl(), ttl);
        } else {
            redisTemplate.opsForValue().set(URL_CACHE_PREFIX + shortCode, url.getLongUrl(), Duration.ofHours(24));
        }

        clickAnalyticsService.recordClick(shortCode, request.getRemoteAddr());
        log.info("Redirect served. shortCode={}", shortCode);
        return url.getLongUrl();
    }

    public List<UrlResponseDTO> getUserUrl(String email) {

        log.info("Fetching URLs for user={}", email);

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> {
                    log.warn("User not found: {}", email);
                    return new UserNotFoundException(email);
                });

        return user.getUrls()
                .stream()
                .map(this::toUrlResponseDTO)
                .toList();
    }

    public List<ClickResponseDTO> getAnalytics(String shortCode) {

        log.info("Fetching analytics for shortCode={}", shortCode);

        Url url = urlRepository.findByShortCode(shortCode)
                .orElseThrow(() -> {
                    log.warn("Analytics requested for unknown shortCode={}", shortCode);
                    return new UrlNotFoundException(shortCode);
                });

        List<Click> clicks = clickRepository.findAllByUrl(url);

        log.info(
                "Analytics fetched. shortCode={}, clickCount={}",
                shortCode,
                clicks.size()
        );

        return clicks.stream()
                .map(this::toClickResponseDTO)
                .toList();
    }

    private String generateShortCode() {
        StringBuilder code = new StringBuilder();
        for (int i = 0; i < 6; i++) {
            code.append(CHARACTERS.charAt(
                    ThreadLocalRandom.current().nextInt(62)));
        }
        return code.toString();
    }


    private UrlResponseDTO toUrlResponseDTO(Url url){
        UrlResponseDTO response=new UrlResponseDTO();
        response.setShortCode(url.getShortCode());
        response.setLongUrl(url.getLongUrl());
        response.setCreatedAt(url.getCreatedAt());
        response.setExpiresAt(url.getExpiresAt());
        response.setClickCount(clickRepository.countByUrl(url));
        return response;
    }

    private ClickResponseDTO toClickResponseDTO(Click click){
        ClickResponseDTO response=new ClickResponseDTO();
        response.setLongUrl(click.getUrl().getLongUrl());
        response.setShortCode(click.getUrl().getShortCode());
        response.setClickedAt(click.getClickedAt());
        response.setIpAddress(click.getIpAddress());
        return response;
    }
}