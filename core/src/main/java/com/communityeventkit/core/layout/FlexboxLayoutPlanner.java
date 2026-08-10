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
        double width = target.width();
        double height = target.height();
        // Proportional to the shorter side: a wide, short banner needs a small margin.
        double padding = Math.min(width, height) * 0.05;
        double gap = padding * 0.5;

        List<Component> components = new ArrayList<>();

        double logoSide = Math.min(height * 0.14, width * 0.14);
        double headerHeight = height * (target.isPortrait() ? 0.18 : 0.22);
        double headerWidth = width - 2 * padding - logoSide - gap;
        components.add(new Component.Header(
                new Box(padding, padding, headerWidth, headerHeight),
                SizeConstraints.of(headerWidth, headerHeight),
                event.title(),
                event.organization()));

        components.add(new Component.OrgLogos(
                new Box(width - padding - logoSide, padding, logoSide, logoSide),
                SizeConstraints.square(logoSide),
                event.organization(),
                event.branding() == null ? null : event.branding().logo()));

        double badgeHeight = Math.max(height * 0.08, Math.min(height * 0.12, 56));
        double badgeWidth = Math.min(width * 0.45, width - 2 * padding);
        components.add(new Component.DateBadge(
                new Box(padding, padding + headerHeight + gap, badgeWidth, badgeHeight),
                SizeConstraints.of(badgeWidth, badgeHeight),
                messages.date(event.date()),
                event.time()));

        double footerHeight = height * 0.10;
        double qrSide = Math.min(width * 0.12, height * 0.20);
        boolean hasQr = event.registrationUrl() != null && !event.registrationUrl().isBlank();
        // The QR sits in the bottom strip, so the cards must stop above it.
        double bottomStrip = Math.max(footerHeight, hasQr ? qrSide : 0);
        double contentTop = padding + headerHeight + gap + badgeHeight + gap;
        double contentBottom = height - padding - bottomStrip - gap;

        Arrangement arrangement = Arrangement.forTalkCount(event.talks().size());
        components.addAll(speakerCards(event.talks(), arrangement,
                new Box(padding, contentTop, width - 2 * padding, contentBottom - contentTop)));

        if (hasQr) {
            components.add(new Component.QrCode(
                    new Box(padding, height - padding - qrSide, qrSide, qrSide),
                    SizeConstraints.square(qrSide),
                    event.registrationUrl(),
                    messages.get("banner.registerCaption")));
        }

        double footerX = padding + (hasQr ? qrSide + gap : 0);
        double footerWidth = width - padding - footerX;
        components.add(new Component.Footer(
                new Box(footerX, height - padding - footerHeight, footerWidth, footerHeight * 0.6),
                SizeConstraints.of(footerWidth, footerHeight * 0.6),
                event.location() == null ? "" : event.location().oneLine()));

        components.add(new Component.SponsorStrip(
                new Box(footerX, height - padding - footerHeight * 0.4, footerWidth, footerHeight * 0.4),
                SizeConstraints.of(footerWidth, footerHeight * 0.4),
                sponsorLogos(event)));

        return new LayoutPlan(target, arrangement.id(), List.copyOf(components));
    }

    private List<Component> speakerCards(List<Talk> talks, Arrangement arrangement, Box area) {
        List<Component> cards = new ArrayList<>();
        double gap = Math.min(area.width(), area.height()) * 0.04;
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
