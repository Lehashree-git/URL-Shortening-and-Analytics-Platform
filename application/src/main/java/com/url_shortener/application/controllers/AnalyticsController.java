
package com.url_shortener.application.controllers;

import java.util.Map;
import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.url_shortener.application.models.UrlDocument;
import com.url_shortener.application.services.analytics.AnalyticsService;
import com.url_shortener.application.repositories.ClickEventRepository;

@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    public AnalyticsController(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @GetMapping("/overview")
    public Map<String, Long> getOverview() {
        return Map.of(
            "totalUrls", analyticsService.getTotalUrls(),
            "totalClicks", analyticsService.getTotalClicks()
        );
    }

    @GetMapping("/clicks")
    public Map<String, Object> getUrlClicks(
            @RequestParam String shortCode) {
        return Map.of(
            "shortCode", shortCode,
            "totalClicks", analyticsService.getClicksForUrl(shortCode)
        );
    }

    @GetMapping("/top")
    public List<UrlDocument> getTopPerformingUrls() {
        return analyticsService.getTopPerformingUrls();
    }

    @GetMapping("/daily")
    public List<ClickEventRepository.DailyClickResult> getDailyClickTrends() {
        return analyticsService.getDailyClickTrends();
    }
}
