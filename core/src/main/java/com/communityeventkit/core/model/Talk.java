package com.communityeventkit.core.model;

import jakarta.validation.constraints.NotBlank;
import java.util.List;

/**
 * A single agenda item. Single-presenter and multi-presenter YAML entries are
 * both normalized into this shape by {@link TalkDeserializer}.
 */
public record Talk(
        @NotBlank String title,
        String role,
        String company,
        List<Presenter> presenters) {

    public Talk {
        presenters = presenters == null ? List.of() : List.copyOf(presenters);
    }

    public boolean isPanel() {
        return presenters.size() > 2;
    }

    public String presenterNames() {
        return String.join(", ", presenters.stream().map(Presenter::name).toList());
    }
}
