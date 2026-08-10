package com.communityeventkit.generator.render;

import com.communityeventkit.core.render.Java2DRenderer;
import com.communityeventkit.core.render.Renderer;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;
import org.eclipse.microprofile.config.inject.ConfigProperty;

/**
 * Chooses the renderer to draw with. The browser-based renderer produces the
 * richer output; the Java2D one always works, so a machine without a browser
 * still gets deterministic banners.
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
        return switch (configured) {
            case QutePlaywrightRenderer.ID -> playwright;
            case Java2DRenderer.ID -> java2d;
            default -> playwright.isAvailable() ? playwright : java2d;
        };
    }

    public List<Renderer> all() {
        return List.of(playwright, java2d);
    }
}
