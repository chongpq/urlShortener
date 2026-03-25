package au.com.originenergy.url_shortener.service;

import au.com.originenergy.url_shortener.dto.UrlResponse;
import au.com.originenergy.url_shortener.model.UrlRecord;
import au.com.originenergy.url_shortener.repository.UrlRepository;
import au.com.originenergy.url_shortener.util.AppConstants;
import io.seruco.encoding.base62.Base62;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Instant;

@Service
public class UrlService {

    private final SecureRandom secureRandom = new SecureRandom();
    private final Base62 base62 = Base62.createInstance();

    private final UrlRepository urlRepository;
    private final String baseUrl;

    public UrlService(UrlRepository urlRepository, @Value("${app.base-url:" + AppConstants.DEFAULT_BASE_URL + "}") String baseUrl) {
        this.urlRepository = urlRepository;
        this.baseUrl = baseUrl.endsWith("/") ? baseUrl : baseUrl + "/";
    }

    public UrlResponse shortenUrl(String originalUrl) {
        Instant createdAt = Instant.now();
        UrlRecord urlRecord = new UrlRecord(originalUrl, createdAt);

        while (true) {
            String shortCode = generateBase62Code(AppConstants.SHORT_CODE_LENGTH);
            try {
                urlRepository.save(shortCode, urlRecord);
                return new UrlResponse(shortCode, getFullShortUrl(shortCode), originalUrl, createdAt);
            } catch (DuplicateKeyException e) {
                // Collision occurred, loop and try another code
            }
        }
    }

    public String getOriginalUrl(String shortCode) {
        return urlRepository.findByShortCode(shortCode)
                .map(UrlRecord::originalUrl)
                .orElseThrow(() -> new EmptyResultDataAccessException(AppConstants.ERROR_MSG_NOT_FOUND, 1));
    }

    public UrlResponse getUrlInfo(String shortCode) {
        return urlRepository.findByShortCode(shortCode)
                .map(record -> new UrlResponse(shortCode, getFullShortUrl(shortCode), record.originalUrl(), record.createdAt()))
                .orElseThrow(() -> new EmptyResultDataAccessException(AppConstants.ERROR_MSG_NOT_FOUND, 1));
    }

    private String getFullShortUrl(String shortCode) {
        String fullBasePath = baseUrl.endsWith(AppConstants.PATH_SEPARATOR) ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
        return fullBasePath + AppConstants.API_V1_BASE_PATH + AppConstants.PATH_SEPARATOR + shortCode;
    }

    private String generateBase62Code(int length) {
        byte[] randomBytes = new byte[AppConstants.RANDOM_BYTE_LENGTH];
        secureRandom.nextBytes(randomBytes);
        String code = new String(base62.encode(randomBytes));
        
        // Ensure the code is exactly 'length' characters long
        if (code.length() > length) {
            return code.substring(0, length);
        } else if (code.length() < length) {
            StringBuilder sb = new StringBuilder(code);
            while (sb.length() < length) {
                sb.append(AppConstants.PADDING_CHARACTER);
            }
            return sb.toString();
        }
        return code;
    }
}
