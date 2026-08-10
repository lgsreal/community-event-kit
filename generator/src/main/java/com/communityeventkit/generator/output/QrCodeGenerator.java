package com.communityeventkit.generator.output;

import com.communityeventkit.core.ai.AiProvider;
import com.communityeventkit.core.model.Event;
import com.communityeventkit.core.qr.QrCodes;
import com.communityeventkit.core.theme.Theme;
import jakarta.enterprise.context.ApplicationScoped;
import java.nio.file.Path;
import java.util.Locale;

/** QR code pointing at the registration URL. */
@ApplicationScoped
public class QrCodeGenerator implements OutputGenerator {

    @Override
    public String id() {
        return "qr-code";
    }

    @Override
    public String fileName() {
        return "qr-code.png";
    }

    @Override
    public void generate(Event event, Theme theme, AiProvider ai, Locale locale, Path outputDir) {
        String url = event.registrationUrl();
        if (url == null || url.isBlank()) {
            return;
        }
        Outputs.write(outputDir, fileName(), QrCodes.png(url, 512));
    }
}
