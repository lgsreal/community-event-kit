package com.communityeventkit.generator.output.banner;

import com.communityeventkit.core.ai.AiProvider;
import com.communityeventkit.core.i18n.Messages;
import com.communityeventkit.core.layout.LayoutJson;
import com.communityeventkit.core.layout.LayoutPlan;
import com.communityeventkit.core.layout.LayoutPlanner;
import com.communityeventkit.core.layout.RenderTarget;
import com.communityeventkit.core.model.Event;
import com.communityeventkit.core.theme.Theme;
import com.communityeventkit.generator.output.OutputGenerator;
import com.communityeventkit.generator.output.Outputs;
import com.communityeventkit.generator.render.RendererSelector;
import java.nio.file.Path;
import java.util.Locale;

/**
 * Plans a banner for one canvas and hands the plan to a renderer. Every banner
 * output is this class with a different {@link RenderTarget}.
 */
public abstract class BannerGenerator implements OutputGenerator {

    private final LayoutPlanner planner;
    private final RendererSelector renderers;

    protected BannerGenerator(LayoutPlanner planner, RendererSelector renderers) {
        this.planner = planner;
        this.renderers = renderers;
    }

    protected abstract RenderTarget target();

    @Override
    public String id() {
        return target().id() + "-banner";
    }

    @Override
    public String fileName() {
        return target().id() + "-banner.png";
    }

    @Override
    public void generate(Event event, Theme theme, AiProvider ai, Locale locale, Path outputDir) {
        LayoutPlan plan = planner.plan(event, target(), Messages.of(locale));
        Outputs.write(outputDir, target().id() + "-layout.json", LayoutJson.write(plan));
        Outputs.write(outputDir, fileName(), renderers.active().render(plan, theme));
    }
}
