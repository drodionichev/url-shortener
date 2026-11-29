package ru.drodionichev.storage;

import ru.drodionichev.model.ShortLink;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;


public class LinkStorage {
    private final Map<String, ShortLink> links = new LinkedHashMap<>();

    public void save(ShortLink link) {
        String shortCode = link.getShortCode();
        links.put(shortCode,link);
    }

    public ShortLink findByCode(String shortCode) {
        return links.get(shortCode);
    }

    public void delete(String shortCode) {
        links.remove(shortCode);
    }

    public boolean exists(String shortCode) {
        return links.containsKey(shortCode);
    }
}
