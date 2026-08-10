package com.communityeventkit.core.layout;

import com.communityeventkit.core.i18n.Messages;
import com.communityeventkit.core.model.Event;

/** Turns an event into positioned components for a given canvas. */
public interface LayoutPlanner {

    LayoutPlan plan(Event event, RenderTarget target, Messages messages);
}
