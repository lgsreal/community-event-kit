package com.communityeventkit.generator.render;

import com.communityeventkit.core.layout.Box;
import io.quarkus.qute.TemplateExtension;

/** Font sizes in the banner template are fractions of the component height. */
@TemplateExtension
public final class BoxExtensions {

    private BoxExtensions() {
    }

    /** {@code percent} of the component height, rounded to whole pixels. */
    public static long scale(Box box, int percent) {
        return Math.round(box.height() * percent / 100.0);
    }
}
