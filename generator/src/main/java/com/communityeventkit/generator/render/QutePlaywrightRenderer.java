package com.communityeventkit.generator.render;

import com.communityeventkit.core.layout.Component;
import com.communityeventkit.core.layout.LayoutPlan;
import com.communityeventkit.core.qr.QrCodes;
import com.communityeventkit.core.render.Renderer;
import com.communityeventkit.core.theme.Theme;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import io.quarkus.qute.Location;
import io.quarkus.qute.Template;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.HashMap;
import java.util.Map;
import org.jboss.logging.Logger;

/**
 * Renders the layout plan as HTML with Qute and screenshots it with a headless
 * browser. Positions come from the plan only; the template just paints.
 */
@ApplicationScoped
public class QutePlaywrightRenderer implements Renderer {

    public static final String ID = "playwright";

    private static final Logger LOG = Logger.getLogger(QutePlaywrightRenderer.class);

    /**
     * Without this the driver prints a page-long list of missing system
     * libraries; the launch failure alone tells us to fall back.
     */
    private static final Playwright.CreateOptions QUIET = new Playwright.CreateOptions()
            .setEnv(Map.of("PLAYWRIGHT_SKIP_VALIDATE_HOST_REQUIREMENTS", "1"));
    private static final BrowserType.LaunchOptions HEADLESS = new BrowserType.LaunchOptions().setHeadless(true);

    private final Template template;
    private volatile Boolean available;

    public QutePlaywrightRenderer(@Location("render/banner.html") Template template) {
        this.template = template;
    }

    @Override
    public String id() {
        return ID;
    }

    /** A browser launch is the only reliable probe; the result never changes at runtime. */
    @Override
    public boolean isAvailable() {
        Boolean known = available;
        if (known != null) {
            return known;
        }
        try (Playwright playwright = Playwright.create(QUIET);
                Browser browser = playwright.chromium().launch(HEADLESS)) {
            available = browser.isConnected();
        } catch (RuntimeException e) {
            LOG.infof("Headless browser unavailable (%s); falling back to the Java2D renderer", firstLine(e));
            available = false;
        }
        return available;
    }

    /** Playwright reports missing system libraries over dozens of lines. */
    private static String firstLine(RuntimeException e) {
        String message = e.getMessage();
        if (message == null || message.isBlank()) {
            return e.getClass().getSimpleName();
        }
        return message.lines().findFirst().orElse(message).trim();
    }

    @Override
    public byte[] render(LayoutPlan plan, Theme theme) {
        String html = template
                .data("plan", plan)
                .data("theme", theme)
                .data("qr", qrDataUris(plan))
                .render();

        try (Playwright playwright = Playwright.create(QUIET);
                Browser browser = playwright.chromium().launch(HEADLESS)) {
            Page page = browser.newPage(new Browser.NewPageOptions()
                    .setViewportSize(plan.target().width(), plan.target().height())
                    .setDeviceScaleFactor(1));
            page.setContent(html);
            return page.screenshot(new Page.ScreenshotOptions().setFullPage(false));
        }
    }

    private Map<String, String> qrDataUris(LayoutPlan plan) {
        Map<String, String> uris = new HashMap<>();
        for (Component.QrCode qr : plan.componentsOfType(Component.QrCode.class)) {
            uris.put(qr.content(), QrCodes.dataUri(qr.content(), (int) Math.round(qr.box().width())));
        }
        return uris;
    }
}
