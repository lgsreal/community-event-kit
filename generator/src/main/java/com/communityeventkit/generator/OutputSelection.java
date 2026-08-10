package com.communityeventkit.generator;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Maps the CLI subset flags to generator ids, so the UI can offer the same groups. */
public final class OutputSelection {

    public static final Map<String, List<String>> GROUPS = Map.of(
            "youtube", List.of("youtube-banner"),
            "social", List.of("instagram-feed-banner", "instagram-story-banner", "linkedin-banner",
                    "linkedin-post", "twitter-post", "instagram-caption", "whatsapp-message",
                    "event-description"),
            "email", List.of("confirmation-email"),
            "website", List.of("website"),
            "agenda", List.of("agenda"),
            "qr", List.of("qr-code"));

    private OutputSelection() {
    }

    public static Set<String> expand(Set<String> groups) {
        Set<String> ids = new LinkedHashSet<>();
        for (String group : groups) {
            ids.addAll(GROUPS.getOrDefault(group, List.of(group)));
        }
        return ids;
    }
}
