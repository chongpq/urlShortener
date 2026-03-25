package au.com.originenergy.url_shortener.controller;

import au.com.originenergy.url_shortener.dto.UrlRequest;
import au.com.originenergy.url_shortener.dto.UrlResponse;
import au.com.originenergy.url_shortener.service.UrlService;
import au.com.originenergy.url_shortener.util.AppConstants;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping(AppConstants.API_V1_BASE_PATH)
public class UrlController {

    private final UrlService urlService;

    public UrlController(UrlService urlService) {
        this.urlService = urlService;
    }

    @PostMapping(AppConstants.PATH_SEPARATOR)
    public ResponseEntity<UrlResponse> shortenUrl(@Valid @RequestBody UrlRequest request) {
        UrlResponse response = urlService.shortenUrl(request.url());
        return ResponseEntity.created(URI.create(AppConstants.API_V1_BASE_PATH + AppConstants.PATH_SEPARATOR + response.shortCode() + AppConstants.INFO_PATH_SUFFIX))
                .body(response);
    }

    @GetMapping(AppConstants.PATH_SEPARATOR + "{shortCode}")
    public ResponseEntity<Void> redirectToOriginalUrl(@PathVariable String shortCode) {
        String originalUrl = urlService.getOriginalUrl(shortCode);
        return ResponseEntity.status(HttpStatus.FOUND)
                .header(HttpHeaders.LOCATION, originalUrl)
                .build();
    }

    @GetMapping(AppConstants.PATH_SEPARATOR + "{shortCode}" + AppConstants.INFO_PATH_SUFFIX)
    public ResponseEntity<UrlResponse> getUrlInfo(@PathVariable String shortCode) {
        UrlResponse response = urlService.getUrlInfo(shortCode);
        return ResponseEntity.ok(response);
    }
}
