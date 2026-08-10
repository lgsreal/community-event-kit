package com.communityeventkit.generator.output.text;

import com.communityeventkit.core.ai.AiProvider;
import com.communityeventkit.core.i18n.Messages;
import com.communityeventkit.core.model.Event;
import com.communityeventkit.core.theme.Theme;
import com.communityeventkit.generator.output.OutputGenerator;
import com.communityeventkit.generator.output.Outputs;
import jakarta.enterprise.context.ApplicationScoped;
import java.nio.file.Path;
import java.util.Locale;

/** Forwardable message for WhatsApp and Telegram groups. */
@ApplicationScoped
public class ChatMessageGenerator implements OutputGenerator {

    @Override
    public String id() {
        return "whatsapp-message";
    }

    @Override
    public String fileName() {
        return "whatsapp-message.md";
    }

    @Override
    public void generate(Event event, Theme theme, AiProvider ai, Locale locale, Path outputDir) {
        Outputs.write(outputDir, fileName(), ai.generateChatMessage(event, Messages.of(locale)));
    }
}
