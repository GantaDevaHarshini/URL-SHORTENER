package com.harshini.shortener.dto;

import com.harshini.shortener.model.Link;
import java.time.LocalDateTime;

public record LinkResponse(
        String shortCode,
        String shortUrl,
        String originalUrl,
        long clickCount,
        LocalDateTime createdAt,
        LocalDateTime lastAccessedAt,
        LocalDateTime expiresAt,
        boolean expired
) {
    public static LinkResponse from(Link l, String baseUrl) {
        return new LinkResponse(
                l.getShortCode(),
                baseUrl + "/" + l.getShortCode(),
                l.getOriginalUrl(),
                l.getClickCount(),
                l.getCreatedAt(),
                l.getLastAccessedAt(),
                l.getExpiresAt(),
                l.isExpired());
    }
}
