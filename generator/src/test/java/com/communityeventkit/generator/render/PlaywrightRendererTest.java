package com.communityeventkit.generator.render;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.communityeventkit.core.i18n.Messages;
import com.communityeventkit.core.layout.LayoutPlanner;
import com.communityeventkit.core.layout.RenderTarget;
import com.communityeventkit.core.model.EventParser;
import com.communityeventkit.core.theme.ThemeLoader;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Path;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * Needs a headless browser, so it is tagged and skipped unless
 * {@code mvn verify -Pplaywright} is used.
 */
@QuarkusTest
@Tag("playwright")
class PlaywrightRendererTest {

    @Inject
    QutePlaywrightRenderer renderer;

    @Inject
    LayoutPlanner planner;

    @Inject
    EventParser parser;

    @Inject
    ThemeLoader themes;

    @Test
    void rendersTheYoutubeBannerAtTheRequestedSize() throws IOException {
        var plan = planner.plan(parser.parse(Path.of("..", "events", "aug26.yml")), RenderTarget.YOUTUBE,
                Messages.of(Messages.PT_BR));

        byte[] png = renderer.render(plan, themes.load("minimal"));

        var image = ImageIO.read(new ByteArrayInputStream(png));
        assertTrue(png.length > 1000);
        assertEquals(RenderTarget.YOUTUBE.width(), image.getWidth());
        assertEquals(RenderTarget.YOUTUBE.height(), image.getHeight());
    }
}
