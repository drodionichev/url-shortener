package ru.drodionichev.service;

import ru.drodionichev.config.AppConfig;
import ru.drodionichev.model.ShortLink;
import ru.drodionichev.storage.LinkStorage;

import java.net.URI;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

public class LinkService {
    private final LinkStorage storage = new LinkStorage();
    private final AppConfig appConfig = new AppConfig();
    private final LinkCleanupScheduler cleanupScheduler =
            new LinkCleanupScheduler(storage);

    public ShortLink createLink(String originalUrl, UUID ownerId, int maxClicks) {
        validateUrl(originalUrl);

        if (ownerId == null) {
            throw new IllegalArgumentException("Владелец не может быть пустым");
        }

        if (maxClicks <= 0) {
            throw new IllegalArgumentException("Лимит должен быть больше нуля");
        }

        Instant createdAt = Instant.now();
        Instant expiresAt = createdAt.plus(appConfig.getTtlHours(), ChronoUnit.HOURS);
        String shortCode = generateShortCode();

        ShortLink shortLink = new ShortLink(originalUrl, shortCode, ownerId, createdAt, expiresAt, maxClicks);
        storage.save(shortLink);
        return shortLink;
    }

    private String generateShortCode() {
        String shortCode = UUID.randomUUID().toString().substring(0, 8);
        while (storage.exists(shortCode)) {
            shortCode = UUID.randomUUID().toString().substring(0, 8);
        }
        return shortCode;
    }

    public String resolveLink(String shortCode) {
        ShortLink link = storage.findByCode(shortCode);

        if (link == null) {
            throw new IllegalArgumentException("Ссылка не найдена");
        }

        if (link.isExpired()) {
            throw new IllegalArgumentException("Срок действия ссылки истёк");
        }

        if (link.isLimitReached()) {
            throw new IllegalArgumentException("Лимит переходов исчерпан");
        }

        link.incrementClickCount();
        return link.getOriginalUrl();
    }

    public void updateMaxClicks(String shortCode, UUID ownerId, int newMaxClicks) {
        ShortLink link = getOwnedLink(shortCode, ownerId);
        link.setMaxClicks(newMaxClicks);

    }

    public void deleteLink(String shortCode, UUID ownerId) {
        getOwnedLink(shortCode, ownerId);
        storage.delete(shortCode);
    }

    private ShortLink getOwnedLink(String shortCode, UUID ownerId) {
        ShortLink link = storage.findByCode(shortCode);
        if (link == null) {
            throw new IllegalArgumentException("Не найдена ссылка");
        }

        if (!link.getOwnerId().equals(ownerId)) {
            throw new IllegalArgumentException("Вы не владелец ссылки");
        }

        return link;


    }

    public ShortLink getLink(String shortCode) {
        return storage.findByCode(shortCode);
    }

    private void validateUrl(String originalUrl) {
        if (originalUrl == null || originalUrl.isBlank()) {
            throw new IllegalArgumentException("URL не может быть пустым");
        }

        URI uri = URI.create(originalUrl);

        String scheme = uri.getScheme();
        String host = uri.getHost();


        if (scheme == null ||
                (!scheme.equalsIgnoreCase("http") && !scheme.equalsIgnoreCase("https"))) {
            throw new IllegalArgumentException("Поддерживаются только HTTP и HTTPS");
        }

        if (host == null) {
            throw new IllegalArgumentException("host не может быть пустым");
        }
    }

    public void startCleanup() {
        cleanupScheduler.start();
    }

    public void stopCleanup() {
        cleanupScheduler.stop();
    }
}
