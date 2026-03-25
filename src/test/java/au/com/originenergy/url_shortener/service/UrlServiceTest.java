package au.com.originenergy.url_shortener.service;

import au.com.originenergy.url_shortener.dto.UrlResponse;
import au.com.originenergy.url_shortener.model.UrlRecord;
import au.com.originenergy.url_shortener.repository.UrlRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.dao.EmptyResultDataAccessException;

import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UrlServiceTest {

    @Mock
    private UrlRepository urlRepository;

    private UrlService urlService;
    private final String baseUrl = "http://short.ly/";

    @BeforeEach
    void setUp() {
        urlService = new UrlService(urlRepository, baseUrl);
    }

    @Test
    void shouldShortenUrl() {
        String originalUrl = "https://example.com/very/long/url";

        UrlResponse response = urlService.shortenUrl(originalUrl);

        assertNotNull(response);
        assertEquals(originalUrl, response.originalUrl());
        assertTrue(response.shortUrl().startsWith(baseUrl + "api/"));
        assertNotNull(response.shortCode());
        assertEquals(8, response.shortCode().length());

        ArgumentCaptor<String> codeCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<UrlRecord> recordCaptor = ArgumentCaptor.forClass(UrlRecord.class);
        verify(urlRepository).save(codeCaptor.capture(), recordCaptor.capture());

        assertEquals(response.shortCode(), codeCaptor.getValue());
        assertEquals(originalUrl, recordCaptor.getValue().originalUrl());
        assertNotNull(recordCaptor.getValue().createdAt());
    }

    @Test
    void shouldRetryOnCollision() {
        String originalUrl = "https://example.com";
        // First call throws DuplicateKeyException, second call succeeds
        doThrow(new DuplicateKeyException("Collision"))
            .doNothing()
            .when(urlRepository).save(anyString(), any(UrlRecord.class));

        UrlResponse response = urlService.shortenUrl(originalUrl);

        assertNotNull(response);
        verify(urlRepository, times(2)).save(anyString(), any(UrlRecord.class));
    }

    @Test
    void shouldGetOriginalUrl() {
        String shortCode = "abc12345";
        String originalUrl = "https://example.com";
        when(urlRepository.findByShortCode(shortCode)).thenReturn(Optional.of(new UrlRecord(originalUrl, Instant.now())));

        String retrievedUrl = urlService.getOriginalUrl(shortCode);

        assertEquals(originalUrl, retrievedUrl);
    }

    @Test
    void shouldThrowExceptionWhenGettingNonExistentOriginalUrl() {
        when(urlRepository.findByShortCode("nonexist")).thenReturn(Optional.empty());

        assertThrows(EmptyResultDataAccessException.class, () -> urlService.getOriginalUrl("nonexist"));
    }
    
    @Test
    void shouldGetUrlInfo() {
        String shortCode = "abc12345";
        String originalUrl = "https://example.com";
        Instant now = Instant.now();
        when(urlRepository.findByShortCode(shortCode)).thenReturn(Optional.of(new UrlRecord(originalUrl, now)));

        UrlResponse infoResponse = urlService.getUrlInfo(shortCode);

        assertEquals(shortCode, infoResponse.shortCode());
        assertEquals(originalUrl, infoResponse.originalUrl());
        assertEquals(now, infoResponse.createdAt());
        assertEquals(baseUrl + "api/" + shortCode, infoResponse.shortUrl());
    }
}
