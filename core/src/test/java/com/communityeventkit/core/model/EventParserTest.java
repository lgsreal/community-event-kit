package com.communityeventkit.core.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class EventParserTest {

    private final EventParser parser = new EventParser();

    @Test
    void normalizesSingleAndMultiPresenterEntries() {
        Event event = parser.parse("""
                title: Meetup
                date: 2026-08-26
                time: "19:00"
                location:
                  name: Hub
                  city: São Paulo
                registration:
                  url: https://example.org
                branding:
                  organization: Community
                speakers:
                  - name: Ada
                    role: Engineer
                    company: ACME
                    photo: ada.png
                    talk:
                      title: Serverless
                  - names: [Alan, Barbara]
                    photos: [alan.png, barbara.png]
                    talk:
                      title: Panel
                """);

        assertEquals("Meetup", event.title());
        assertEquals(LocalDate.of(2026, 8, 26), event.date());
        assertEquals(2, event.talks().size());

        Talk single = event.talks().get(0);
        assertEquals("Serverless", single.title());
        assertEquals(1, single.presenters().size());
        assertEquals("Ada", single.presenters().get(0).name());
        assertEquals("ada.png", single.presenters().get(0).photo());
        assertEquals("Engineer", single.role());

        Talk panel = event.talks().get(1);
        assertEquals(2, panel.presenters().size());
        assertEquals("Alan", panel.presenters().get(0).name());
        assertEquals("barbara.png", panel.presenters().get(1).photo());
        assertEquals("Alan, Barbara", panel.presenterNames());
    }

    @Test
    void acceptsFlatTalkTitleAndSpeakerWithoutTalk() {
        Event event = parser.parse("""
                title: Meetup
                date: 2026-08-26
                speakers:
                  - name: Grace
                    title: Debugging
                """);

        assertEquals("Debugging", event.talks().get(0).title());
        assertEquals("Grace", event.talks().get(0).presenters().get(0).name());
    }

    @Test
    void rejectsEventWithoutTalks() {
        EventValidationException failure = assertThrows(EventValidationException.class, () -> parser.parse("""
                title: Meetup
                date: 2026-08-26
                speakers: []
                """));
        assertTrue(failure.getMessage().toLowerCase().contains("speakers")
                || failure.getMessage().toLowerCase().contains("talks"));
    }

    @Test
    void rejectsEventWithoutTitleOrDate() {
        assertThrows(EventValidationException.class, () -> parser.parse("""
                date: 2026-08-26
                speakers:
                  - name: Ada
                    talk:
                      title: Serverless
                """));
    }
}
