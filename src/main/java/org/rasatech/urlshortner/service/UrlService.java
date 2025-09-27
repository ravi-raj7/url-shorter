package org.rasatech.urlshortner.service;

import org.rasatech.urlshortner.dto.Url;
import org.rasatech.urlshortner.repository.UrlRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Random;

@Service
public class UrlService {

    private final UrlRepository urlRepository;
    private final Random random = new Random();
    static final String BASE_URL = "https://www.rasatechnovates.in/";

    public UrlService(UrlRepository urlRepository) {
        this.urlRepository = urlRepository;
    }

    private String generatedShortCode() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";

        StringBuilder sb = new StringBuilder(6);
        for (int i = 0; i < 6; i++) {
            sb.append(chars.charAt(random.nextInt(chars.length())));
        }
        return sb.toString();
    }


    @Transactional
    public String createShortUrl(String originalUrl) {
        String shortCode = generatedShortCode();
        Url urlDto = new Url();
        urlDto.setUrl(originalUrl);
        urlDto.setShortCode(shortCode);
        urlDto.setCreatedAt(LocalDateTime.now());
        urlDto.setUpdatedAt(LocalDateTime.now());
        urlDto.setAccessCount(0);
        urlRepository.save(urlDto);
        return BASE_URL + shortCode;
    }

    public Optional<Url> incrementAccessCount(String shortCode) {
        return urlRepository.findByShortCode(shortCode).map(url -> {
            url.setAccessCount(url.getAccessCount() + 1);
            return urlRepository.save(url);
        });
    }

    public Optional<Url> findOriginalUrl(String shortCode) {
        return urlRepository.findByShortCode(shortCode);
    }
}
