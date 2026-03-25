package au.com.originenergy.url_shortener.repository;

import au.com.originenergy.url_shortener.model.UrlRecord;
import java.util.Optional;

public interface UrlRepository {
    /**
     * Saves a URL record associated with a short code.
     * @param shortCode The unique code for the URL.
     * @param urlRecord The URL record to save.
     * @throws org.springframework.dao.DuplicateKeyException if the shortCode already exists.
     */
    void save(String shortCode, UrlRecord urlRecord);

    Optional<UrlRecord> findByShortCode(String shortCode);
}
