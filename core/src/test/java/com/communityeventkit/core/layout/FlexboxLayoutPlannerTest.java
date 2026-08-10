package com.communityeventkit.core.layout;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.communityeventkit.core.i18n.Messages;
import com.communityeventkit.core.model.Event;
import com.communityeventkit.core.model.EventParser;
import java.util.List;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class FlexboxLayoutPlannerTest {

    private final FlexboxLayoutPlanner planner = new FlexboxLayoutPlanner();
    private final EventParser parser = new EventParser();

    @ParameterizedTest
    @CsvSource({
            "1,single-large",
            "2,two-columns",
            "3,two-plus-one",
            "4,grid-2x2",
            "5,three-plus-two",
            "6,grid-3x2" })
    void picksArrangementByTalkCount(int talks, String arrangement) {
        LayoutPlan plan = planner.plan(event(talks), RenderTarget.YOUTUBE, Messages.of(Messages.PT_BR));

        assertEquals(arrangement, plan.arrangement());
        assertEquals(talks, plan.componentsOfType(Component.SpeakerCard.class).size()
                + plan.componentsOfType(Component.SpeakerPairCard.class).size()
                + plan.componentsOfType(Component.PanelCard.class).size());
    }

    @Test
    void keepsEveryComponentInsideTheCanvas() {
        LayoutPlan plan = planner.plan(event(4), RenderTarget.INSTAGRAM_STORY, Messages.of(Messages.EN));

        for (Component component : plan.components()) {
            Box box = component.box();
            assertTrue(box.x() >= 0 && box.y() >= 0, "component starts off canvas: " + component.kind());
            assertTrue(box.x() + box.width() <= RenderTarget.INSTAGRAM_STORY.width() + 0.5,
                    "component overflows width: " + component.kind());
            assertTrue(box.y() + box.height() <= RenderTarget.INSTAGRAM_STORY.height() + 0.5,
                    "component overflows height: " + component.kind());
        }
    }

    @Test
    void serializesToLayoutJsonAndBack() {
        LayoutPlan plan = planner.plan(event(3), RenderTarget.YOUTUBE, Messages.of(Messages.PT_BR));

        String json = LayoutJson.write(plan);
        LayoutPlan reloaded = LayoutJson.read(json);

        assertFalse(json.isBlank());
        assertEquals(plan.arrangement(), reloaded.arrangement());
        assertEquals(plan.components().size(), reloaded.components().size());
        assertEquals(plan.components().get(0).box(), reloaded.components().get(0).box());
    }

    private Event event(int talks) {
        List<String> entries = IntStream.rangeClosed(1, talks)
                .mapToObj(i -> "  - name: Speaker " + i + "\n    talk:\n      title: Talk " + i)
                .toList();
        return parser.parse("""
                title: Meetup
                date: 2026-08-26
                branding:
                  organization: Community
                registration:
                  url: https://example.org
                speakers:
                """ + String.join("\n", entries) + "\n");
    }
}
