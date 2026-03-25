package au.com.originenergy.url_shortener.model;

import java.time.Instant;

public record UrlRecord(
    String originalUrl,
    Instant createdAt
) {}
