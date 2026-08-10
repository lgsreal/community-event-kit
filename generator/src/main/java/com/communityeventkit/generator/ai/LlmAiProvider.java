package com.communityeventkit.generator.ai;

import com.communityeventkit.core.ai.AiProvider;
import com.communityeventkit.core.ai.NoOpAiProvider;
import com.communityeventkit.core.i18n.Messages;
import com.communityeventkit.core.model.Event;
import java.util.List;
import org.jboss.logging.Logger;

/**
 * Shared behaviour of the LLM-backed providers: ask the model, fall back to the
 * deterministic templates when the call fails or no key is configured.
 */
abstract class LlmAiProvider implements AiProvider {

    private static final Logger LOG = Logger.getLogger(LlmAiProvider.class);

    private final CopywriterAiService copywriter;
    private final NoOpAiProvider fallback;

    protected LlmAiProvider(CopywriterAiService copywriter, NoOpAiProvider fallback) {
        this.copywriter = copywriter;
        this.fallback = fallback;
    }

    @Override
    public String generateLinkedInPost(Event event, Messages messages) {
        return attempt(() -> copywriter.linkedInPost(language(messages), event.title(),
                messages.date(event.date()), event.organization(), agenda(event), registration(event)),
                () -> fallback.generateLinkedInPost(event, messages));
    }

    @Override
    public String generateTweet(Event event, Messages messages) {
        return attempt(() -> copywriter.tweet(language(messages), event.title(),
                messages.date(event.date()), registration(event)),
                () -> fallback.generateTweet(event, messages));
    }

    @Override
    public String generateDescription(Event event, Messages messages) {
        return attempt(() -> copywriter.description(language(messages), event.title(),
                messages.date(event.date()), location(event), agenda(event), registration(event)),
                () -> fallback.generateDescription(event, messages));
    }

    @Override
    public String generateInstagramCaption(Event event, Messages messages) {
        return attempt(() -> copywriter.instagramCaption(language(messages), event.title(),
                messages.date(event.date()), location(event), agenda(event), registration(event),
                fallback.hashtags(event)),
                () -> fallback.generateInstagramCaption(event, messages));
    }

    @Override
    public String generateChatMessage(Event event, Messages messages) {
        return attempt(() -> copywriter.chatMessage(language(messages), event.title(),
                messages.date(event.date()), event.time() == null ? "" : event.time(),
                location(event), agenda(event), registration(event)),
                () -> fallback.generateChatMessage(event, messages));
    }

    @Override
    public String suggestTheme(Event event) {
        return fallback.suggestTheme(event);
    }

    @Override
    public List<String> suggestColors(Event event) {
        return fallback.suggestColors(event);
    }

    private String attempt(java.util.function.Supplier<String> call, java.util.function.Supplier<String> onFailure) {
        try {
            return call.get();
        } catch (RuntimeException e) {
            LOG.warnf("AI provider '%s' unavailable (%s); using deterministic copy", id(), e.getMessage());
            return onFailure.get();
        }
    }

    private static String language(Messages messages) {
        return messages.locale().getDisplayLanguage(java.util.Locale.ENGLISH)
                + " (" + messages.tag() + ")";
    }

    private static String agenda(Event event) {
        return String.join("\n", event.talks().stream()
                .map(talk -> "- " + talk.title() + " (" + talk.presenterNames() + ")")
                .toList());
    }

    private static String registration(Event event) {
        return event.registrationUrl() == null ? "" : event.registrationUrl();
    }

    private static String location(Event event) {
        return event.location() == null ? "" : event.location().oneLine();
    }
}
