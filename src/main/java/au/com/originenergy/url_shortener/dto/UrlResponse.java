package au.com.originenergy.url_shortener.dto;

import java.time.Instant;

public record UrlResponse(
    String shortCode,
    String shortUrl,
    String originalUrl,
    Instant createdAt
) {}
