package com.communityeventkit.generator.ai;

import com.communityeventkit.core.ai.AiProvider;
import com.communityeventkit.core.ai.NoOpAiProvider;
import io.quarkus.arc.All;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;

/** Resolves the {@code --provider} value to a provider bean. */
@ApplicationScoped
public class AiProviders {

    private final List<AiProvider> providers;

    public AiProviders(@All List<AiProvider> providers) {
        this.providers = providers;
    }

    public List<String> ids() {
        return providers.stream().map(AiProvider::id).sorted().toList();
    }

    public AiProvider byId(String id) {
        String wanted = id == null || id.isBlank() ? NoOpAiProvider.ID : id;
        return providers.stream()
                .filter(provider -> provider.id().equals(wanted))
                .findFirst()
                .orElseGet(this::noOp);
    }

    private AiProvider noOp() {
        return providers.stream()
                .filter(provider -> provider.id().equals(NoOpAiProvider.ID))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No default AI provider available"));
    }
}
