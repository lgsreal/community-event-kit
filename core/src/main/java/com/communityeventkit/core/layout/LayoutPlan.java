package com.communityeventkit.core.layout;

import java.util.List;

/** The renderer-agnostic description of one asset. */
public record LayoutPlan(RenderTarget target, String arrangement, List<Component> components) {

    public LayoutPlan {
        components = components == null ? List.of() : List.copyOf(components);
    }

    public <T extends Component> List<T> componentsOfType(Class<T> type) {
        return components.stream().filter(type::isInstance).map(type::cast).toList();
    }
}
