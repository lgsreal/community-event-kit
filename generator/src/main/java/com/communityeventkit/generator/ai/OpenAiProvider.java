package com.communityeventkit.generator.ai;

import com.communityeventkit.core.ai.NoOpAiProvider;
import jakarta.inject.Singleton;

/** {@code --provider openai}, driven by {@code quarkus.langchain4j.openai.*}. */
@Singleton
public class OpenAiProvider extends LlmAiProvider {

    public OpenAiProvider(CopywriterAiService copywriter, NoOpAiProvider fallback) {
        super(copywriter, fallback);
    }

    @Override
    public String id() {
        return "openai";
    }
}
