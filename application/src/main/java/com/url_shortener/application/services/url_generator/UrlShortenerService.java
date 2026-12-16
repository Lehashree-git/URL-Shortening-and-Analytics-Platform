
package com.url_shortener.application.services.url_generator;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.url_shortener.application.services.storage.UrlStorageService;

@Service
public class UrlShortenerService {

    private final UrlStorageService urlStorageService;
    private final GenerateIDService generateIDService;
    private final GenerateShortUrl generateShortUrl;

    @Value("${shortener.base-url}")
    private String baseUrl;

    public UrlShortenerService(
            GenerateIDService generateIDService,
            GenerateShortUrl generateShortUrl,
            UrlStorageService urlStorageService) {

        this.generateIDService = generateIDService;
        this.generateShortUrl = generateShortUrl;
        this.urlStorageService = urlStorageService;
    }

    public String shorten(String longUrl) {
        String id = generateIDService.generateID();
        String shortCode = generateShortUrl.generateShortUrl(id);

        urlStorageService.saveUrl(shortCode, longUrl);

        return baseUrl + "/" + shortCode;
    }
}
