package au.com.originenergy.url_shortener.repository;

import au.com.originenergy.url_shortener.model.UrlRecord;
import au.com.originenergy.url_shortener.util.AppConstants;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class InMemoryUrlRepository implements UrlRepository {

    private final ConcurrentHashMap<String, UrlRecord> store = new ConcurrentHashMap<>();

    @Override
    public void save(String shortCode, UrlRecord urlRecord) {
        if (store.putIfAbsent(shortCode, urlRecord) != null) {
            throw new DuplicateKeyException(AppConstants.ERROR_MSG_COLLISION + shortCode);
        }
    }

    @Override
    public Optional<UrlRecord> findByShortCode(String shortCode) {
        return Optional.ofNullable(store.get(shortCode));
    }
}
