package com.communityeventkit.generator.render;

import com.communityeventkit.core.render.Java2DRenderer;
import com.communityeventkit.core.render.Renderer;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;
import org.eclipse.microprofile.config.inject.ConfigProperty;

/**
 * Chooses the renderer to draw with. The Java2D one is the default because it
 * needs nothing installed and is byte-for-byte deterministic; the browser-based
 * renderer is opt-in with {@code cek.renderer=playwright} and falls back when
 * no browser can be launched.
 */
@ApplicationScoped
public class RendererSelector {

    private final QutePlaywrightRenderer playwright;
    private final Java2DRenderer java2d = new Java2DRenderer();
    private final String configured;

    public RendererSelector(
            QutePlaywrightRenderer playwright,
            @ConfigProperty(name = "cek.renderer", defaultValue = "auto") String configured) {
        this.playwright = playwright;
        this.configured = configured;
    }

    public Renderer active() {
        return QutePlaywrightRenderer.ID.equals(configured) && playwright.isAvailable()
                ? playwright
                : java2d;
    }

    public List<Renderer> all() {
        return List.of(playwright, java2d);
    }
}
