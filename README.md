# Origin Energy URL Shortener API

A simple URL Shortener API built with Java 21 and Spring Boot. It provides endpoints to shorten long URLs, redirect short URLs to their original destinations, and retrieve metadata about shortened URLs.

## Features
- **Modern Java (21):** Extensively uses immutable record constructs for Data Transfer Objects (DTOs) and data models to reduce boilerplate. Configured to use Virtual Threads for maximum concurrency and optimal scaling.
- **Shorten URLs:** Generates a unique, short, non-sequential Base62 code using the `io.seruco.encoding:base62` library. This safely generates URL-friendly strings without conflicting with Base64 issues like `+` or `/` characters, while looping securely to guarantee uniqueness.
- **Redirects:** Performs a clean HTTP `302 Found` redirection using the `Location` header when accessing the short code.
- **URL Info (Optional Requirement):** Retrieves rich metadata (original URL, short code, and creation timestamp), securely handled via the in-memory persistence layer.
- **API Contracts & Validations:** Uses Hibernate's `@URL` and `@NotBlank` constraint annotations. If an invalid URL is provided, the API automatically triggers a `400 Bad Request` mapping with field-level details.
- **Thread-Safe Storage:** Uses a `ConcurrentHashMap` in the `InMemoryUrlRepository` bean to handle concurrency effortlessly across the virtual threads.
- **Automated Verification:** Fully covered by JUnit 5 tests.

## Requirements
- Java 21
- Gradle

## How to Run Locally

1. Clone or navigate to the project directory.
2. Build and run the application using the Gradle wrapper:

```bash
./gradlew bootRun
```

The server will start on `http://localhost:8080/`.

## API Endpoints

### 1. Shorten a URL
- **Endpoint:** `POST /api/`
- **Content-Type:** `application/json`
- **Request Body:**
  ```json
  {
    "url": "https://www.originenergy.com.au/electricity-gas/plans.html"
  }
  ```
- **Response:** `201 Created`
  ```json
  {
    "shortCode": "a1B2c3d4",
    "shortUrl": "http://localhost:8080/api/a1B2c3d4",
    "originalUrl": "https://www.originenergy.com.au/electricity-gas/plans.html",
    "createdAt": "2026-03-23T10:00:00Z"
  }
  ```

### 2. Redirect to Original URL
- **Endpoint:** `GET /api/{shortCode}`
- **Response:** `302 Found` with the `Location` header set to the original URL.

### 3. Get Original URL Info (Optional Requirement)
- **Endpoint:** `GET /api/{shortCode}/info`
- **Response:** `200 OK`
  ```json
  {
    "shortCode": "a1B2c3d4",
    "shortUrl": "http://localhost:8080/api/a1B2c3d4",
    "originalUrl": "https://www.originenergy.com.au/electricity-gas/plans.html",
    "createdAt": "2026-03-23T10:00:00Z"
  }
  ```

## Running Tests
To run the automated unit and integration tests:

```bash
./gradlew test
```

### Test Coverage Details
- **`InMemoryUrlRepositoryTest`**: Verifies read/write integrity.
- **`UrlServiceTest`**: Verifies Base62 mechanics using Mockito.
- **`UrlControllerTest`**: Operates as an integration layer confirming HTTP routing and response formats without spinning up full complex web contexts.

## Architectural Decisions
- **Java 21 Records:** Used for DTOs and Data Models to ensure immutability and reduce boilerplate.
- **Base62 Encoding:** Handled by the `io.seruco.encoding:base62` library. Chosen over Base64 as it avoids non-URL-safe characters (like `+` and `/`), making the short codes directly usable in URLs without further encoding.
- **In-Memory Store:** Implemented using `ConcurrentHashMap` within `InMemoryUrlRepository` to safely handle concurrent requests.

## Security Audit
To ensure the security and integrity of the project's dependencies, a Software Composition Analysis (SCA) check was performed using Snyk. This was instrumental in selecting the `io.seruco.encoding:base62` library and ensuring no known vulnerabilities were introduced.

```text
Testing /Users/Paul/Projects/url_shortener...

Organization:      chongpq
Package manager:   gradle
Target file:       build.gradle.kts
Project name:      url_shortener
Open source:       no
Project path:      /Users/Paul/Projects/url_shortener
Licenses:          enabled

✔ Tested 80 dependencies for known issues, no vulnerable paths found.
```
