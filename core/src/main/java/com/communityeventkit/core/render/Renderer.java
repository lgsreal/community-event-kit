package com.communityeventkit.core.render;

import com.communityeventkit.core.layout.LayoutPlan;
import com.communityeventkit.core.theme.Theme;

/**
 * Draws a plan. Renderers never make layout decisions: every position and size
 * already comes from the {@link LayoutPlan}.
 */
public interface Renderer {

    String id();

    byte[] render(LayoutPlan plan, Theme theme);

    /** Whether this renderer can run here (e.g. a browser is installed). */
    default boolean isAvailable() {
        return true;
    }
}
