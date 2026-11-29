package ru.drodionichev.storage;

import ru.drodionichev.model.ShortLink;
import java.util.LinkedHashMap;
import java.util.Map;

public class LinkStorage {
    private final Map<String, ShortLink> links = new LinkedHashMap<>();

    public synchronized void save(ShortLink link) {
        String shortCode = link.getShortCode();
        links.put(shortCode,link);
    }

    public synchronized ShortLink findByCode(String shortCode) {
        return links.get(shortCode);
    }

    public synchronized void delete(String shortCode) {
        links.remove(shortCode);
    }

    public synchronized boolean exists(String shortCode) {
        return links.containsKey(shortCode);
    }

    public synchronized void removeExpiredLinks() {
        links.values().removeIf(link -> link.isExpired());
    }
}
