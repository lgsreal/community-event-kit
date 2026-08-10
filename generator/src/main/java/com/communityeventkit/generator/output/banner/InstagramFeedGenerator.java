package com.communityeventkit.generator.output.banner;

import com.communityeventkit.core.layout.LayoutPlanner;
import com.communityeventkit.core.layout.RenderTarget;
import com.communityeventkit.generator.render.RendererSelector;
import jakarta.inject.Singleton;

/** {@code instagram-feed} banner. */
@Singleton
public class InstagramFeedGenerator extends BannerGenerator {

    public InstagramFeedGenerator(LayoutPlanner planner, RendererSelector renderers) {
        super(planner, renderers);
    }

    @Override
    protected RenderTarget target() {
        return RenderTarget.INSTAGRAM_FEED;
    }
}
