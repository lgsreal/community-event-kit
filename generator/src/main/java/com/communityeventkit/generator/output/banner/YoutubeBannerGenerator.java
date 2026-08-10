package com.communityeventkit.generator.output.banner;

import com.communityeventkit.core.layout.LayoutPlanner;
import com.communityeventkit.core.layout.RenderTarget;
import com.communityeventkit.generator.render.RendererSelector;
import jakarta.inject.Singleton;

/** {@code youtube} banner. */
@Singleton
public class YoutubeBannerGenerator extends BannerGenerator {

    public YoutubeBannerGenerator(LayoutPlanner planner, RendererSelector renderers) {
        super(planner, renderers);
    }

    @Override
    protected RenderTarget target() {
        return RenderTarget.YOUTUBE;
    }
}
