package au.com.originenergy.url_shortener.repository;

import au.com.originenergy.url_shortener.model.UrlRecord;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DuplicateKeyException;

import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryUrlRepositoryTest {

    private InMemoryUrlRepository repository;

    @BeforeEach
    void setUp() {
        repository = new InMemoryUrlRepository();
    }

    @Test
    void shouldSaveAndRetrieveUrlRecord() {
        String shortCode = "abc12345";
        UrlRecord record = new UrlRecord("https://example.com", Instant.now());
        
        repository.save(shortCode, record);
        
        Optional<UrlRecord> retrieved = repository.findByShortCode(shortCode);
        assertTrue(retrieved.isPresent());
        assertEquals("https://example.com", retrieved.get().originalUrl());
    }

    @Test
    void shouldThrowExceptionOnDuplicateSave() {
        String shortCode = "duplicate";
        UrlRecord record = new UrlRecord("https://example.com", Instant.now());
        repository.save(shortCode, record);

        assertThrows(DuplicateKeyException.class, () -> repository.save(shortCode, record));
    }

    @Test
    void shouldReturnEmptyForNonExistentCode() {
        Optional<UrlRecord> retrieved = repository.findByShortCode("nonexist");
        assertFalse(retrieved.isPresent());
    }
}
