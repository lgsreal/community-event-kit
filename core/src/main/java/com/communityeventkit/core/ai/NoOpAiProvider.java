package com.communityeventkit.core.ai;

import com.communityeventkit.core.i18n.Messages;
import com.communityeventkit.core.model.Event;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Default;
import java.util.List;

/**
 * Deterministic default: templated copy, zero API keys, identical output on
 * every run.
 */
@Default
@ApplicationScoped
public class NoOpAiProvider implements AiProvider {

    public static final String ID = "none";

    @Override
    public String id() {
        return ID;
    }

    @Override
    public String generateLinkedInPost(Event event, Messages messages) {
        return messages.format("social.linkedinPost", event.title(), messages.date(event.date()),
                event.organization(), talkList(event), registration(event));
    }

    @Override
    public String generateTweet(Event event, Messages messages) {
        return messages.format("social.tweet", event.title(), messages.date(event.date()), registration(event));
    }

    @Override
    public String generateDescription(Event event, Messages messages) {
        return messages.format("social.description", event.title(), messages.date(event.date()),
                location(event), talkList(event), registration(event));
    }

    @Override
    public String generateInstagramCaption(Event event, Messages messages) {
        return messages.format("social.instagramCaption", event.title(), messages.date(event.date()),
                location(event), talkList(event), registration(event), hashtags(event));
    }

    @Override
    public String generateChatMessage(Event event, Messages messages) {
        return messages.format("social.chatMessage", event.title(), messages.date(event.date()),
                time(event), location(event), talkList(event), registration(event));
    }

    @Override
    public String suggestTheme(Event event) {
        return event.themeName();
    }

    @Override
    public List<String> suggestColors(Event event) {
        return List.of("#1a264d", "#bf9933");
    }

    private static String talkList(Event event) {
        return String.join("\n", event.talks().stream()
                .map(talk -> "- " + talk.title() + " (" + talk.presenterNames() + ")")
                .toList());
    }

    private static String registration(Event event) {
        String url = event.registrationUrl();
        return url == null ? "" : url;
    }

    private static String time(Event event) {
        return event.time() == null ? "" : event.time();
    }

    /** Organization name as a single tag, next to a few evergreen community ones. */
    public String hashtags(Event event) {
        String organization = event.organization() == null ? "" : event.organization();
        String tag = organization.replaceAll("[^\\p{Alnum}]", "");
        return (tag.isBlank() ? "" : "#" + tag + " ") + "#techcommunity #meetup #devcommunity";
    }

    private static String location(Event event) {
        return event.location() == null ? "" : event.location().oneLine();
    }
}
