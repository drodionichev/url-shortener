package ru.drodionichev.service;

import ru.drodionichev.model.ShortLink;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

public class LinkService {
    private final Map<String, ShortLink> links = new LinkedHashMap<>();

    public ShortLink createLink(String originalUrl, UUID ownerId, int maxClicks){
        Instant createdAt = Instant.now();
        Instant expiresAt = createdAt.plus(24, ChronoUnit.HOURS);
        String shortCode = generateShortCode();

        ShortLink shortLink = new ShortLink(originalUrl, shortCode, ownerId, createdAt, expiresAt, maxClicks);
        links.put(shortCode,shortLink);
        return shortLink;
    }

    private String generateShortCode(){
        String shortCode = UUID.randomUUID().toString().substring(0, 8);
        while (links.containsKey(shortCode)){
            shortCode = UUID.randomUUID().toString().substring(0, 8);
        }
        return shortCode;
    }

    public String resolveLink(String shortCode) {
        ShortLink link = getLink(shortCode);

        if(link == null){
            throw new IllegalArgumentException("Ссылка не найдена");
        }

        if(link.isExpired()){
            throw new IllegalArgumentException("Срок действия ссылки истёк");
        }

        if (link.isLimitReached()){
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
        links.remove(shortCode);
    }

    private ShortLink getOwnedLink(String shortCode, UUID ownerId) {
        ShortLink link = getLink(shortCode);
        if(link == null){
            throw new IllegalArgumentException ("Не найдена ссылка");
        }

        if (!link.getOwnerId().equals(ownerId)){
            throw new IllegalArgumentException("Вы не владелец ссылки");
        }

        return link;
    }

    public ShortLink getLink(String shortCode) {
        return links.get(shortCode);
    }
}
