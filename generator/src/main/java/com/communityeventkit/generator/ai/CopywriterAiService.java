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
