package com.communityeventkit.core.ai;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.communityeventkit.core.i18n.Messages;
import com.communityeventkit.core.model.Event;
import com.communityeventkit.core.model.EventParser;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class NoOpAiProviderTest {

    private static Event event;

    private final NoOpAiProvider provider = new NoOpAiProvider();

    @BeforeAll
    static void parseSampleEvent() throws IOException {
        event = new EventParser().parse(Files.readString(Path.of("..", "events", "aug26.yml")));
    }

    @Test
    void instagramCaptionEndsWithHashtagsAndPointsToTheBio() {
        String caption = provider.generateInstagramCaption(event, Messages.of("en"));

        assertTrue(caption.contains(event.title()), caption);
        assertTrue(caption.contains("link in bio"), caption);
        List<String> lines = caption.lines().toList();
        String last = lines.get(lines.size() - 1);
        assertTrue(last.startsWith("#CommunityEventKit"), last);
        assertTrue(last.contains("#techcommunity"), last);
    }

    @Test
    void chatMessageIsForwardableAndCarriesTheRegistrationLink() {
        String message = provider.generateChatMessage(event, Messages.of("pt-BR"));

        assertTrue(message.startsWith("*" + event.title() + "*"), message);
        assertTrue(message.contains(event.registrationUrl()), message);
        assertFalse(message.contains("#"), message);
    }

    @Test
    void bothChannelsFollowTheSelectedLocale() {
        assertTrue(provider.generateChatMessage(event, Messages.of("en")).contains("Register:"));
        assertTrue(provider.generateChatMessage(event, Messages.of("pt-BR")).contains("Inscreva-se:"));
        assertTrue(provider.generateInstagramCaption(event, Messages.of("pt-BR")).contains("na bio"));
    }
}
