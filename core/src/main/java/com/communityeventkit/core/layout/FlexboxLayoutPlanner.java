package com.communityeventkit.core.layout;

import com.communityeventkit.core.i18n.Messages;
import com.communityeventkit.core.model.Event;
import com.communityeventkit.core.model.Talk;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.ArrayList;
import java.util.List;

/**
 * Row-based planner: the {@link Arrangement} table decides how many speaker
 * cards go on each row, then space is divided evenly within the content area.
 */
@ApplicationScoped
public class FlexboxLayoutPlanner implements LayoutPlanner {

    @Override
    public LayoutPlan plan(Event event, RenderTarget target, Messages messages) {
        double padding = target.width() * 0.05;
        double width = target.width();
        double height = target.height();

        List<Component> components = new ArrayList<>();
        double headerHeight = height * (target.isPortrait() ? 0.18 : 0.24);
        components.add(new Component.Header(
                new Box(padding, padding, width - 2 * padding, headerHeight),
                SizeConstraints.of(width - 2 * padding, headerHeight),
                event.title(),
                event.organization()));

        double badgeHeight = height * 0.08;
        double badgeWidth = Math.min(width * 0.45, width - 2 * padding);
        components.add(new Component.DateBadge(
                new Box(padding, padding + headerHeight, badgeWidth, badgeHeight),
                SizeConstraints.of(badgeWidth, badgeHeight),
                messages.date(event.date()),
                event.time()));

        double logoSide = Math.min(height * 0.12, width * 0.2);
        components.add(new Component.OrgLogos(
                new Box(width - padding - logoSide, padding, logoSide, logoSide),
                SizeConstraints.square(logoSide),
                event.organization(),
                event.branding() == null ? null : event.branding().logo()));

        double footerHeight = height * 0.10;
        double contentTop = padding + headerHeight + badgeHeight + height * 0.02;
        double contentBottom = height - padding - footerHeight;

        Arrangement arrangement = Arrangement.forTalkCount(event.talks().size());
        components.addAll(speakerCards(event.talks(), arrangement,
                new Box(padding, contentTop, width - 2 * padding, contentBottom - contentTop)));

        double qrSide = Math.min(footerHeight * 1.4, width * 0.14);
        if (event.registrationUrl() != null && !event.registrationUrl().isBlank()) {
            components.add(new Component.QrCode(
                    new Box(width - padding - qrSide, height - padding - qrSide, qrSide, qrSide),
                    SizeConstraints.square(qrSide),
                    event.registrationUrl(),
                    messages.get("banner.registerCaption")));
        }

        components.add(new Component.Footer(
                new Box(padding, contentBottom, width - 2 * padding - qrSide, footerHeight),
                SizeConstraints.of(width - 2 * padding - qrSide, footerHeight),
                event.location() == null ? "" : event.location().oneLine()));

        components.add(new Component.SponsorStrip(
                new Box(padding, height - padding - footerHeight * 0.4, width * 0.4, footerHeight * 0.4),
                SizeConstraints.of(width * 0.4, footerHeight * 0.4),
                sponsorLogos(event)));

        return new LayoutPlan(target, arrangement.id(), List.copyOf(components));
    }

    private List<Component> speakerCards(List<Talk> talks, Arrangement arrangement, Box area) {
        List<Component> cards = new ArrayList<>();
        double gap = area.width() * 0.02;
        int rowCount = arrangement.rows().size();
        double rowHeight = (area.height() - gap * (rowCount - 1)) / Math.max(rowCount, 1);

        int index = 0;
        for (int row = 0; row < rowCount; row++) {
            int columns = arrangement.rows().get(row);
            double cardWidth = (area.width() - gap * (columns - 1)) / columns;
            double y = area.y() + row * (rowHeight + gap);
            for (int column = 0; column < columns && index < talks.size(); column++, index++) {
                Box box = new Box(area.x() + column * (cardWidth + gap), y, cardWidth, rowHeight);
                cards.add(card(talks.get(index), box));
            }
        }
        return cards;
    }

    private Component card(Talk talk, Box box) {
        SizeConstraints constraints = SizeConstraints.of(box.width(), box.height());
        if (talk.presenters().size() > 2) {
            return new Component.PanelCard(box, constraints, talk.title(), talk.presenters());
        }
        if (talk.presenters().size() == 2) {
            return new Component.SpeakerPairCard(box, constraints, talk.title(), talk.presenters());
        }
        return new Component.SpeakerCard(
                box,
                constraints,
                talk.title(),
                talk.role(),
                talk.company(),
                talk.presenters().isEmpty() ? null : talk.presenters().get(0));
    }

    private List<String> sponsorLogos(Event event) {
        if (event.branding() == null || event.branding().sponsorLogo() == null) {
            return List.of();
        }
        return List.of(event.branding().sponsorLogo());
    }
}
