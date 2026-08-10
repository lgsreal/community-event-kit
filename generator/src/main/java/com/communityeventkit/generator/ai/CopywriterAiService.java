package com.communityeventkit.generator.ai;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import io.quarkiverse.langchain4j.RegisterAiService;
import jakarta.enterprise.context.ApplicationScoped;

/** LLM-backed copywriting. Only text; never layout. */
@RegisterAiService
@ApplicationScoped
public interface CopywriterAiService {

    @SystemMessage("You write concise, friendly announcements for tech community events. "
            + "Answer in the requested language and return plain text only.")
    @UserMessage("""
            Write a LinkedIn post in {language} announcing this event.
            Title: {title}
            Date: {date}
            Organization: {organization}
            Agenda:
            {agenda}
            Registration: {registration}
            """)
    String linkedInPost(String language, String title, String date, String organization,
            String agenda, String registration);

    @SystemMessage("You write concise announcements for tech community events, under 280 characters.")
    @UserMessage("Write a tweet in {language} announcing {title} on {date}. Registration: {registration}")
    String tweet(String language, String title, String date, String registration);

    @SystemMessage("You write Instagram captions for tech community events: an attention-grabbing "
            + "first line, short lines with emoji, a call to action, and hashtags on the last line only. "
            + "Instagram captions cannot contain clickable links, so point people to the link in bio.")
    @UserMessage("""
            Write an Instagram caption in {language} for this event.
            Title: {title}
            Date: {date}
            Location: {location}
            Agenda:
            {agenda}
            Registration (mention as link in bio, do not paste it): {registration}
            Hashtags to end with: {hashtags}
            """)
    String instagramCaption(String language, String title, String date, String location,
            String agenda, String registration, String hashtags);

    @SystemMessage("You write short messages to be forwarded in WhatsApp and Telegram groups: "
            + "warm and direct, at most a few short lines, *single asterisks* for bold, a couple of "
            + "emoji, no hashtags, and the registration link written out in full.")
    @UserMessage("""
            Write a WhatsApp/Telegram message in {language} for this event.
            Title: {title}
            Date: {date}
            Time: {time}
            Location: {location}
            Agenda:
            {agenda}
            Registration: {registration}
            """)
    String chatMessage(String language, String title, String date, String time, String location,
            String agenda, String registration);

    @SystemMessage("You write markdown descriptions for tech community events.")
    @UserMessage("""
            Write a markdown description in {language} for this event.
            Title: {title}
            Date: {date}
            Location: {location}
            Agenda:
            {agenda}
            Registration: {registration}
            """)
    String description(String language, String title, String date, String location,
            String agenda, String registration);
}
