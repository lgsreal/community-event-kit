package com.communityeventkit.generator.ai;

import com.communityeventkit.core.ai.NoOpAiProvider;
import jakarta.inject.Singleton;

/**
 * {@code --provider anthropic}. Selecting it requires
 * {@code quarkus.langchain4j.chat-model.provider=anthropic} so the shared
 * copywriter service talks to Claude.
 */
@Singleton
public class AnthropicProvider extends LlmAiProvider {

    public AnthropicProvider(CopywriterAiService copywriter, NoOpAiProvider fallback) {
        super(copywriter, fallback);
    }

    @Override
    public String id() {
        return "anthropic";
    }
}
