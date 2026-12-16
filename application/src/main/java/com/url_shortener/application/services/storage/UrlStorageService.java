
package com.url_shortener.application.services.storage;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.url_shortener.application.models.UrlDocument;
import com.url_shortener.application.models.ClickEvent;
import com.url_shortener.application.repositories.UrlRepository;
import com.url_shortener.application.repositories.ClickEventRepository;

import java.util.List;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class UrlStorageService {

    @Autowired
    private RedisStorageService redisStorageService;

    @Autowired
    private UrlRepository urlRepository;

    @Autowired
    private ClickEventRepository clickEventRepository;

    // Save shortened URL in MongoDB and Redis
    public void saveUrl(String shortCode, String longUrl) {
        UrlDocument document = new UrlDocument(shortCode, longUrl);
        urlRepository.save(document);
        redisStorageService.saveUrl(shortCode, longUrl);
    }

    // Get all shortened URLs
    public List<UrlDocument> getAllUrls() {
        return urlRepository.findAll();
    }

    // Update an existing shortened URL
    public void updateUrl(String shortCode, String newLongUrl) {

        UrlDocument urlDocument = urlRepository.findByShortCode(shortCode);

        if (urlDocument == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Short URL not found"
            );
        }

        urlDocument.setLongUrl(newLongUrl);

        urlRepository.save(urlDocument);

        redisStorageService.saveUrl(shortCode, newLongUrl);
    }

    // Delete shortened URL
    public void deleteUrl(String shortCode) {

        UrlDocument urlDocument = urlRepository.findByShortCode(shortCode);

        if (urlDocument == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Short URL not found"
            );
        }

        urlRepository.delete(urlDocument);

        redisStorageService.deleteUrl(shortCode);

        clickEventRepository.deleteAll(
                clickEventRepository.findAll().stream()
                        .filter(event -> event.getShortCode().equals(shortCode))
                        .toList()
        );
    }

    // Retrieve original URL
    public String getLongUrl(String shortCode) {

        String cachedUrl = redisStorageService.getLongUrl(shortCode);

        if (cachedUrl != null) {
            return cachedUrl;
        }

        UrlDocument urlDocument = urlRepository.findByShortCode(shortCode);

        if (urlDocument != null) {
            redisStorageService.saveUrl(shortCode, urlDocument.getLongUrl());
            return urlDocument.getLongUrl();
        }

        return null;
    }

    // Increment clicks and record timestamp
    public void incrementHits(String shortCode) {

        UrlDocument urlDocument = urlRepository.findByShortCode(shortCode);

        if (urlDocument == null) {
            return;
        }

        Long redisHits = redisStorageService.getUrlHits(shortCode);

        if (redisHits == null || redisHits < urlDocument.getClickCount()) {
            redisStorageService.setUrlHits(shortCode, urlDocument.getClickCount());
        }

        redisStorageService.incrementUrlHits(shortCode);

        ClickEvent clickEvent = new ClickEvent(shortCode);
        clickEventRepository.save(clickEvent);
    }

    // Synchronize Redis clicks to MongoDB every 5 minutes
    @Scheduled(fixedRate = 300000)
    public void syncRedisClicksToMongoDB() {

        try {
            log.info("Syncing Redis click counts to MongoDB");

            Iterable<UrlDocument> allUrls = urlRepository.findAll();

            for (UrlDocument urlDocument : allUrls) {

                String shortCode = urlDocument.getShortCode();
                Long redisHits = redisStorageService.getUrlHits(shortCode);

                if (redisHits != null && redisHits > urlDocument.getClickCount()) {

                    urlDocument.setClickCount(redisHits);
                    urlRepository.save(urlDocument);

                    log.debug(
                            "Updated MongoDB for shortCode: {} with click count: {}",
                            shortCode, redisHits
                    );
                }
            }

            log.info("Successfully synced Redis click counts to MongoDB");

        } catch (Exception e) {
            log.error("Error syncing Redis click counts to MongoDB", e);
        }
    }
}
