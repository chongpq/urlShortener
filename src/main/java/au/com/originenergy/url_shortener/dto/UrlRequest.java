package au.com.originenergy.url_shortener.dto;

import au.com.originenergy.url_shortener.util.AppConstants;
import jakarta.validation.constraints.NotBlank;
import org.hibernate.validator.constraints.URL;

public record UrlRequest(
    @NotBlank(message = AppConstants.VALIDATION_MSG_URL_BLANK)
    @URL(message = AppConstants.VALIDATION_MSG_URL_INVALID)
    String url
) {}
