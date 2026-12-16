
package com.url_shortener.application.models;

import java.time.LocalDateTime;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "click_events")
public class ClickEvent {

    @Id
    private String id;

    private String shortCode;
    private LocalDateTime clickedAt;

    public ClickEvent() {
    }

    public ClickEvent(String shortCode) {
        this.shortCode = shortCode;
        this.clickedAt = LocalDateTime.now();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getShortCode() {
        return shortCode;
    }

    public void setShortCode(String shortCode) {
        this.shortCode = shortCode;
    }

    public LocalDateTime getClickedAt() {
        return clickedAt;
    }

    public void setClickedAt(LocalDateTime clickedAt) {
        this.clickedAt = clickedAt;
    }
}
