package au.com.originenergy.url_shortener.util;

public final class AppConstants {

    private AppConstants() {
        // Private constructor to prevent instantiation
    }

    // API Paths
    public static final String API_V1_BASE_PATH = "/api";
    public static final String INFO_PATH_SUFFIX = "/info";
    public static final String PATH_SEPARATOR = "/";
    
    // URL Generation Logic
    public static final int SHORT_CODE_LENGTH = 8;
    public static final int RANDOM_BYTE_LENGTH = 6;
    public static final char PADDING_CHARACTER = '0';
    
    // Error Messages & Keys
    public static final String ERROR_MSG_NOT_FOUND = "Short URL not found";
    public static final String ERROR_MSG_COLLISION = "Short code collision: ";
    public static final String ERROR_KEY = "error";
    
    // Validation Messages
    public static final String VALIDATION_MSG_URL_BLANK = "URL cannot be blank";
    public static final String VALIDATION_MSG_URL_INVALID = "Invalid URL format";
    
    // Configuration Defaults
    public static final String DEFAULT_BASE_URL = "http://localhost:8080/";
}
