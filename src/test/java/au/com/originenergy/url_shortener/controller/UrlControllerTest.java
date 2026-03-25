package au.com.originenergy.url_shortener.controller;

import au.com.originenergy.url_shortener.dto.UrlRequest;
import au.com.originenergy.url_shortener.dto.UrlResponse;
import au.com.originenergy.url_shortener.service.UrlService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UrlControllerTest {

    @Mock
    private UrlService urlService;

    private UrlController urlController;

    @BeforeEach
    void setUp() {
        urlController = new UrlController(urlService);
    }

    @Test
    void shouldCreateShortUrl() {
        String originalUrl = "https://example.com";
        UrlRequest request = new UrlRequest(originalUrl);
        String shortCode = "abc12345";
        Instant now = Instant.now();
        UrlResponse mockResponse = new UrlResponse(shortCode, "http://short.ly/api/" + shortCode, originalUrl, now);
        
        when(urlService.shortenUrl(originalUrl)).thenReturn(mockResponse);

        ResponseEntity<UrlResponse> response = urlController.shortenUrl(request);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("http://short.ly/api/" + shortCode, response.getBody().shortUrl());
        assertEquals(originalUrl, response.getBody().originalUrl());
        assertEquals("/api/" + shortCode + "/info", response.getHeaders().getLocation().toString());
    }

    @Test
    void shouldRedirectToOriginalUrl() {
        String shortCode = "abc12345";
        String originalUrl = "https://example.com";
        
        when(urlService.getOriginalUrl(shortCode)).thenReturn(originalUrl);

        ResponseEntity<Void> response = urlController.redirectToOriginalUrl(shortCode);

        assertEquals(HttpStatus.FOUND, response.getStatusCode());
        assertNotNull(response.getHeaders().getLocation());
        assertEquals(originalUrl, response.getHeaders().getLocation().toString());
    }

    @Test
    void shouldGetUrlInfo() {
        String shortCode = "abc12345";
        String originalUrl = "https://example.com";
        Instant now = Instant.now();
        UrlResponse mockResponse = new UrlResponse(shortCode, "http://short.ly/api/" + shortCode, originalUrl, now);
        
        when(urlService.getUrlInfo(shortCode)).thenReturn(mockResponse);

        ResponseEntity<UrlResponse> response = urlController.getUrlInfo(shortCode);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(shortCode, response.getBody().shortCode());
        assertEquals(originalUrl, response.getBody().originalUrl());
        assertEquals("http://short.ly/api/" + shortCode, response.getBody().shortUrl());
    }
}
