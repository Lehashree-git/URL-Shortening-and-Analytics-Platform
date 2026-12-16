
package com.url_shortener.application.controllers;

import java.net.URI;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.url_shortener.application.models.UrlDocument;
import com.url_shortener.application.services.storage.UrlStorageService;

@RestController
@RequestMapping("/api/urls")
public class UrlManagementController {

    private final UrlStorageService urlStorageService;

    public UrlManagementController(UrlStorageService urlStorageService) {
        this.urlStorageService = urlStorageService;
    }

    // Get all shortened URLs
    @GetMapping
    public List<UrlDocument> getAllUrls() {
        return urlStorageService.getAllUrls();
    }

    // Update an existing URL
    @PutMapping("/{shortCode}")
    public ResponseEntity<Map<String, String>> updateUrl(
            @PathVariable String shortCode,
            @RequestBody(required = false) Map<String, String> request) {

        if (request == null || request.get("longUrl") == null
                || request.get("longUrl").trim().isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "URL cannot be empty"));
        }

        String newLongUrl = request.get("longUrl").trim();

        try {
            URI uri = URI.create(newLongUrl);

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

        urlStorageService.updateUrl(shortCode, newLongUrl);

        return ResponseEntity.ok(Map.of(
                "message", "URL updated successfully",
                "shortCode", shortCode,
                "longUrl", newLongUrl
        ));
    }

    // Delete a shortened URL
    @DeleteMapping("/{shortCode}")
    public ResponseEntity<Map<String, String>> deleteUrl(
            @PathVariable String shortCode) {

        urlStorageService.deleteUrl(shortCode);

        return ResponseEntity.ok(Map.of(
                "message", "URL deleted successfully",
                "shortCode", shortCode
        ));
    }
}
