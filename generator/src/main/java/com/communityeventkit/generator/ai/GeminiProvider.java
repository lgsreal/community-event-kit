package com.communityeventkit.generator.ai;

import com.communityeventkit.core.ai.NoOpAiProvider;
import com.communityeventkit.core.ai.AiProvider;
import com.communityeventkit.core.i18n.Messages;
import com.communityeventkit.core.model.Event;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;

/**
 * Skeleton for Gemini. Until a binding is wired up it behaves like the
 * deterministic provider, so {@code --provider gemini} never breaks a run.
 */
@ApplicationScoped
public class GeminiProvider implements AiProvider {

    private final NoOpAiProvider fallback;

    public GeminiProvider(NoOpAiProvider fallback) {
        this.fallback = fallback;
    }

    @Override
    public String id() {
        return "gemini";
    }

    @Override
    public String generateLinkedInPost(Event event, Messages messages) {
        return fallback.generateLinkedInPost(event, messages);
    }

    @Override
    public String generateTweet(Event event, Messages messages) {
        return fallback.generateTweet(event, messages);
    }

    @Override
    public String generateDescription(Event event, Messages messages) {
        return fallback.generateDescription(event, messages);
    }

    @Override
    public String generateInstagramCaption(Event event, Messages messages) {
        return fallback.generateInstagramCaption(event, messages);
    }

    @Override
    public String generateChatMessage(Event event, Messages messages) {
        return fallback.generateChatMessage(event, messages);
    }

    @Override
    public String suggestTheme(Event event) {
        return fallback.suggestTheme(event);
    }

    @Override
    public List<String> suggestColors(Event event) {
        return fallback.suggestColors(event);
    }
}
