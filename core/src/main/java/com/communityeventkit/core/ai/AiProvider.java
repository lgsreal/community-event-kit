package com.communityeventkit.core.ai;

import com.communityeventkit.core.i18n.Messages;
import com.communityeventkit.core.model.Event;

/**
 * Optional text assistance. Providers only influence copy and colour
 * suggestions; layout and rendering stay deterministic.
 */
public interface AiProvider {

    String id();

    String generateLinkedInPost(Event event, Messages messages);

    String generateTweet(Event event, Messages messages);

    String generateDescription(Event event, Messages messages);

    String suggestTheme(Event event);

    java.util.List<String> suggestColors(Event event);
}
