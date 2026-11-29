package ru.drodionichev.model;

import java.time.Instant;
import java.util.UUID;

public class ShortLink {
    private final String originalUrl; // оригинальный URL
    private final String shortCode;   // короткий идентификатор (abc)
    private final UUID ownerId;       // владелец
    private final Instant createdAt;  // дата создания
    private final Instant expiresAt;  // дата истечения
    private int clickCount;     // кол-во переходов
    private int maxClicks;      // допустимое кол-во переходов

    public ShortLink(
            String originalUrl,
            String shortCode,
            UUID ownerId,
            Instant createdAt,
            Instant expiresAt,
            int maxClicks
    ) {
        this.originalUrl = originalUrl;
        this.shortCode = shortCode;
        this.ownerId = ownerId;
        this.createdAt = createdAt;
        this.expiresAt = expiresAt;
        this.maxClicks = maxClicks;
        this.clickCount = 0;
    }

    public void setMaxClicks(int maxClicks) {
        if (maxClicks <= 0){
            throw new IllegalArgumentException("Новый лимит должен быть больше 0");
        }

        this.maxClicks = maxClicks;
    }

    public boolean isExpired() {
        return !Instant.now().isBefore(expiresAt);
    }

    public boolean isLimitReached() {
         return clickCount >= maxClicks;
    }

    public void incrementClickCount() {
        clickCount++;
    }

    public String getOriginalUrl() {
        return originalUrl;
    }

    public String getShortCode() {
        return shortCode;
    }

    public UUID getOwnerId(){
        return ownerId;
    }

    public int getMaxClicks(){
        return maxClicks;
    }

    public int getClickCount(){
        return clickCount;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }
}
