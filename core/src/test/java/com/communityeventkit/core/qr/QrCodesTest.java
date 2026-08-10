package com.communityeventkit.core.qr;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;

class QrCodesTest {

    @Test
    void encodesAReadablePng() throws IOException {
        byte[] png = QrCodes.png("https://example.org/certificate", 256);

        var image = ImageIO.read(new ByteArrayInputStream(png));
        assertEquals(256, image.getWidth());
        assertEquals(256, image.getHeight());
    }

    @Test
    void producesADataUriForTemplates() {
        assertTrue(QrCodes.dataUri("https://example.org", 128).startsWith("data:image/png;base64,"));
    }

    @Test
    void isDeterministic() {
        assertEquals(
                java.util.Arrays.hashCode(QrCodes.png("https://example.org", 128)),
                java.util.Arrays.hashCode(QrCodes.png("https://example.org", 128)));
    }
}
