
package com.url_shortener.application.repositories;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Aggregation;


import com.url_shortener.application.models.ClickEvent;

public interface ClickEventRepository extends MongoRepository<ClickEvent, String> {

    long countByShortCode(String shortCode);

    @Aggregation(pipeline = {
        "{ '$group': { '_id': { '$dateToString': { 'format': '%Y-%m-%d', 'date': '$clickedAt' } }, 'totalClicks': { '$sum': 1 } } }",
        "{ '$sort': { '_id': 1 } }"
    })
    List<DailyClickResult> getDailyClickTrends();

    class DailyClickResult {

        private String id;
        private long totalClicks;

        public DailyClickResult() {
        }

        public String getId() {
            return id;
        }

        public void setId(String id) {
            this.id = id;
        }

        public long getTotalClicks() {
            return totalClicks;
        }

        public void setTotalClicks(long totalClicks) {
            this.totalClicks = totalClicks;
        }
    }
}
