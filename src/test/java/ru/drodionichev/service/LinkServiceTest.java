package ru.drodionichev.service;

import org.junit.jupiter.api.Test;
import ru.drodionichev.model.ShortLink;

import java.time.temporal.ChronoUnit;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class LinkServiceTest {

    @Test
    void shouldCreateLinkWithOriginalUrl() {
        LinkService linkService = new LinkService();
        UUID ownerId = UUID.randomUUID();

        ShortLink link = linkService.createLink("https://google.com", ownerId, 3);

        assertEquals("https://google.com", link.getOriginalUrl());
    }

    @Test
    void shouldCreateLinkWithOwnerId() {
        LinkService linkService = new LinkService();
        UUID ownerId = UUID.randomUUID();

        ShortLink link = linkService.createLink("https://google.com", ownerId, 3);

        assertEquals(ownerId, link.getOwnerId());
    }

    @Test
    void shouldCreateLinkWithMaxClick() {
        LinkService linkService = new LinkService();
        UUID ownerId = UUID.randomUUID();

        ShortLink link = linkService.createLink("https://google.com", ownerId, 3);

        assertEquals(3, link.getMaxClicks());
    }

    @Test
    void shouldGenerateShortCodeWithEightCharacters() {
        LinkService linkService = new LinkService();
        UUID ownerId = UUID.randomUUID();

        ShortLink link = linkService.createLink("https://google.com", ownerId, 3);

        assertEquals(8, link.getShortCode().length());
    }

    @Test
    void shouldIncrementClickCountAfterResolve() {
        LinkService linkService = new LinkService();
        UUID ownerId = UUID.randomUUID();

        ShortLink link = linkService.createLink("https://google.com", ownerId, 3);
        linkService.resolveLink(link.getShortCode());

        assertEquals(1, link.getClickCount());
    }

    @Test
    void shouldThrowExceptionWhenClickLimitReached() {
        LinkService linkService = new LinkService();
        UUID ownerId = UUID.randomUUID();

        ShortLink link = linkService.createLink("https://google.com", ownerId, 2);
        linkService.resolveLink(link.getShortCode());
        linkService.resolveLink(link.getShortCode());

        assertThrows(IllegalArgumentException.class,
                () -> linkService.resolveLink(link.getShortCode()));
        assertEquals(2, link.getClickCount());
    }

    @Test
    void shouldThrowExceptionWhenLinkNotFound() {
        LinkService linkService = new LinkService();

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> linkService.resolveLink("unknown123"));
        assertEquals("Ссылка не найдена", exception.getMessage());
    }

    @Test
    void shouldReturnOriginalUrlWhenResolvingLink() {
        LinkService linkService = new LinkService();
        UUID ownerId = UUID.randomUUID();

        ShortLink link = linkService.createLink("https://google.com", ownerId, 2);
        String resolvedUrl = linkService.resolveLink(link.getShortCode());

        assertEquals("https://google.com", resolvedUrl);
    }

    @Test
    void shouldUpdateMaxClicksForOwner() {
        LinkService linkService = new LinkService();
        UUID ownerId = UUID.randomUUID();
        ShortLink link = linkService.createLink("https://google.com", ownerId, 2);

        linkService.updateMaxClicks(link.getShortCode(), ownerId, 5);

        assertEquals(5, link.getMaxClicks());
    }

    @Test
    void shouldNotUpdateMaxClicksForAnotherUser() {
        LinkService linkService = new LinkService();
        UUID ownerId = UUID.randomUUID();
        UUID anotherOwnerId = UUID.randomUUID();
        ShortLink link = linkService.createLink("https://google.com", ownerId, 2);

        assertThrows(IllegalArgumentException.class,
                () -> linkService.updateMaxClicks(link.getShortCode(), anotherOwnerId, 5));
        assertEquals(2, link.getMaxClicks());
    }

    @Test
    void shouldRejectInvalidMaxClicks() {
        LinkService linkService = new LinkService();
        UUID ownerId = UUID.randomUUID();
        ShortLink link = linkService.createLink("https://google.com", ownerId, 2);

        assertThrows(IllegalArgumentException.class,
                () -> linkService.updateMaxClicks(link.getShortCode(), ownerId, 0));
        assertEquals(2, link.getMaxClicks());
    }

    @Test
    void shouldDeleteLinkForOwner() {
        LinkService linkService = new LinkService();
        UUID ownerId = UUID.randomUUID();
        ShortLink link = linkService.createLink("https://google.com", ownerId, 2);

        linkService.deleteLink(link.getShortCode(), ownerId);

        assertNull(linkService.getLink(link.getShortCode()));
    }

    @Test
    void shouldNotDeleteLinkForAnotherUser() {
        LinkService linkService = new LinkService();
        UUID ownerId = UUID.randomUUID();
        UUID anotherOwnerId = UUID.randomUUID();
        ShortLink link = linkService.createLink("https://google.com", ownerId, 2);

        assertThrows(IllegalArgumentException.class,
                () -> linkService.deleteLink(link.getShortCode(), anotherOwnerId));

        assertNotNull(linkService.getLink(link.getShortCode()));
    }

    @Test
    void shouldRejectInvalidUrl() {
        LinkService linkService = new LinkService();
        UUID ownerId = UUID.randomUUID();

        assertThrows(IllegalArgumentException.class,
                () -> linkService.createLink("hello", ownerId, 2));
    }

    @Test
    void shouldRejectNegativeMaxClicks() {
        LinkService linkService = new LinkService();
        UUID ownerId = UUID.randomUUID();

        assertThrows(IllegalArgumentException.class,
                () -> linkService.createLink("https://google.com", ownerId, -1));
    }

    @Test
    void shouldSetExpirationTimeFromConfig() {
        LinkService linkService = new LinkService();
        UUID ownerId = UUID.randomUUID();

        ShortLink link = linkService.createLink("https://google.com", ownerId, 2);

        assertEquals(24, ChronoUnit.HOURS.between(link.getCreatedAt(), link.getExpiresAt()));
    }
}