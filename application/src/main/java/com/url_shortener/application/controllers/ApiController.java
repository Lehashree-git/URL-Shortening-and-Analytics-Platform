
package com.url_shortener.application.controllers;

import java.net.URI;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.url_shortener.application.models.LongUrl;
import com.url_shortener.application.services.url_generator.UrlShortenerService;

@RestController
@RequestMapping("/api/urls")
public class ApiController {

    private final UrlShortenerService urlShortenerService;

    public ApiController(UrlShortenerService urlShortenerService) {
        this.urlShortenerService = urlShortenerService;
    }

    // Shorten a long URL
    @PostMapping("/shorten")
    public ResponseEntity<?> shortenUrl(@RequestBody LongUrl longUrl) {

        if (longUrl == null || longUrl.getLongUrl() == null
                || longUrl.getLongUrl().trim().isEmpty()) {

            return ResponseEntity.badRequest()
                    .body(Map.of("error", "URL cannot be empty"));
        }

        String originalUrl = longUrl.getLongUrl().trim();

        // Validate URL format
        try {
            URI uri = URI.create(originalUrl);

            if (uri.getHost() == null ||
                    (!"http".equalsIgnoreCase(uri.getScheme())
                    && !"https".equalsIgnoreCase(uri.getScheme()))) {

                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Please provide a valid HTTP or HTTPS URL"));
            }

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Invalid URL format"));
        }

        String shortUrl = urlShortenerService.shorten(originalUrl);

        Map<String, String> responseBody = Map.of(
                "shortUrl", shortUrl,
                "longUrl", originalUrl
        );

        return ResponseEntity.ok()
                .header("Location", shortUrl)
                .body(responseBody);
    }
}
