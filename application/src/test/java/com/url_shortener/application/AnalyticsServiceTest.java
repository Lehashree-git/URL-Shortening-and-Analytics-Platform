
package com.url_shortener.application.services.analytics;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.url_shortener.application.models.UrlDocument;
import com.url_shortener.application.repositories.UrlRepository;
import com.url_shortener.application.repositories.ClickEventRepository;

@ExtendWith(MockitoExtension.class)
class AnalyticsServiceTest {

    @Mock
    private UrlRepository urlRepository;

    @Mock
    private ClickEventRepository clickEventRepository;

    @InjectMocks
    private AnalyticsService analyticsService;

    @Test
    void testGetTotalUrls() {
        when(urlRepository.count()).thenReturn(5L);
        assertEquals(5L, analyticsService.getTotalUrls());
    }

    @Test
    void testGetTotalClicks() {
        when(clickEventRepository.count()).thenReturn(20L);
        assertEquals(20L, analyticsService.getTotalClicks());
    }

    @Test
    void testGetClicksForUrl() {
        when(clickEventRepository.countByShortCode("abc123"))
                .thenReturn(10L);
        assertEquals(10L, analyticsService.getClicksForUrl("abc123"));
    }

    @Test
    void testGetTopPerformingUrls() {
        List<UrlDocument> urls = List.of(
                new UrlDocument("abc123", "https://google.com")
        );

        when(urlRepository.findTop5ByOrderByClickCountDesc())
                .thenReturn(urls);

        assertSame(urls, analyticsService.getTopPerformingUrls());
    }

    @Test
    void testGetDailyClickTrends() {
        ClickEventRepository.DailyClickResult dailyResult =
                new ClickEventRepository.DailyClickResult();

        dailyResult.setId("2026-12-16");
        dailyResult.setTotalClicks(15L);

        List<ClickEventRepository.DailyClickResult> trends =
                List.of(dailyResult);

        when(clickEventRepository.getDailyClickTrends())
                .thenReturn(trends);

        List<ClickEventRepository.DailyClickResult> result =
                analyticsService.getDailyClickTrends();

        assertSame(trends, result);
        assertEquals("2026-12-16", result.get(0).getId());
        assertEquals(15L, result.get(0).getTotalClicks());
    }
}
