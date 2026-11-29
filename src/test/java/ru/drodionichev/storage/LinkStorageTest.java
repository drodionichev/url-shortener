package ru.drodionichev.storage;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import ru.drodionichev.model.ShortLink;

import java.time.Instant;
import java.util.UUID;

class LinkStorageTest {
    @Test
    void shouldRemoveExpiredLinks() {
        LinkStorage storage = new LinkStorage();

        Instant now = Instant.now();

        ShortLink expiredLink = new ShortLink(
                "https://google.com",
                "expired1",
                UUID.randomUUID(),
                now.minusSeconds(7200),
                now.minusSeconds(3600),
                5
        );

        ShortLink activeLink = new ShortLink(
                "https://example.com",
                "active12",
                UUID.randomUUID(),
                now,
                now.plusSeconds(3600),
                5
        );

        storage.save(expiredLink);
        storage.save(activeLink);

        assertTrue(storage.exists("expired1"));
        assertTrue(storage.exists("active12"));

        storage.removeExpiredLinks();

        assertFalse(storage.exists("expired1"));
        assertTrue(storage.exists("active12"));
    }
}