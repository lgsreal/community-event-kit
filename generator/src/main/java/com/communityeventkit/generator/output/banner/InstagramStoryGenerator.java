package com.communityeventkit.generator.output.banner;

import com.communityeventkit.core.layout.LayoutPlanner;
import com.communityeventkit.core.layout.RenderTarget;
import com.communityeventkit.generator.render.RendererSelector;
import jakarta.inject.Singleton;

/** {@code instagram-story} banner. */
@Singleton
public class InstagramStoryGenerator extends BannerGenerator {

    public InstagramStoryGenerator(LayoutPlanner planner, RendererSelector renderers) {
        super(planner, renderers);
    }

    @Override
    protected RenderTarget target() {
        return RenderTarget.INSTAGRAM_STORY;
    }
}
