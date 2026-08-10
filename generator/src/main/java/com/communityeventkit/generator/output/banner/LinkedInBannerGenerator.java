package com.communityeventkit.generator.output.banner;

import com.communityeventkit.core.layout.LayoutPlanner;
import com.communityeventkit.core.layout.RenderTarget;
import com.communityeventkit.generator.render.RendererSelector;
import jakarta.inject.Singleton;

/** {@code linkedin} banner. */
@Singleton
public class LinkedInBannerGenerator extends BannerGenerator {

    public LinkedInBannerGenerator(LayoutPlanner planner, RendererSelector renderers) {
        super(planner, renderers);
    }

    @Override
    protected RenderTarget target() {
        return RenderTarget.LINKEDIN;
    }
}
