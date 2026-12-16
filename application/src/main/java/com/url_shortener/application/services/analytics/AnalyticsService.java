
package com.url_shortener.application.services.analytics;

import java.util.List;

import org.springframework.stereotype.Service;

import com.url_shortener.application.models.UrlDocument;
import com.url_shortener.application.repositories.UrlRepository;
import com.url_shortener.application.repositories.ClickEventRepository;

@Service
public class AnalyticsService {

    private final UrlRepository urlRepository;
    private final ClickEventRepository clickEventRepository;

    public AnalyticsService(
            UrlRepository urlRepository,
            ClickEventRepository clickEventRepository) {

        this.urlRepository = urlRepository;
        this.clickEventRepository = clickEventRepository;
    }

    public long getTotalUrls() {
        return urlRepository.count();
    }

    public long getTotalClicks() {
        return clickEventRepository.count();
    }

    public long getClicksForUrl(String shortCode) {
        return clickEventRepository.countByShortCode(shortCode);
    }

    public List<UrlDocument> getTopPerformingUrls() {
        return urlRepository.findTop5ByOrderByClickCountDesc();
    }

    public List<ClickEventRepository.DailyClickResult> getDailyClickTrends() {
        return clickEventRepository.getDailyClickTrends();
    }
}
