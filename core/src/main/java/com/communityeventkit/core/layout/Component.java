package com.communityeventkit.core.layout;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.communityeventkit.core.model.Presenter;
import java.util.List;

/**
 * A positioned element of a {@link LayoutPlan}. The tree is serializable to
 * {@code layout.json}: planners produce it, renderers consume it, and neither
 * side needs the other.
 */
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "type")
@JsonSubTypes({
        @JsonSubTypes.Type(value = Component.Header.class, name = "header"),
        @JsonSubTypes.Type(value = Component.Footer.class, name = "footer"),
        @JsonSubTypes.Type(value = Component.SpeakerCard.class, name = "speaker-card"),
        @JsonSubTypes.Type(value = Component.SpeakerPairCard.class, name = "speaker-pair-card"),
        @JsonSubTypes.Type(value = Component.PanelCard.class, name = "panel-card"),
        @JsonSubTypes.Type(value = Component.SponsorStrip.class, name = "sponsor-strip"),
        @JsonSubTypes.Type(value = Component.QrCode.class, name = "qr-code"),
        @JsonSubTypes.Type(value = Component.DateBadge.class, name = "date-badge"),
        @JsonSubTypes.Type(value = Component.OrgLogos.class, name = "org-logos")
})
public sealed interface Component {

    Box box();

    SizeConstraints constraints();

    /** Discriminator used by templates and by {@code layout.json}. */
    @com.fasterxml.jackson.annotation.JsonIgnore
    String kind();

    record Header(Box box, SizeConstraints constraints, String title, String subtitle) implements Component {

        @Override
        public String kind() {
            return "header";
        }
    }

    record Footer(Box box, SizeConstraints constraints, String text) implements Component {

        @Override
        public String kind() {
            return "footer";
        }
    }

    record SpeakerCard(
            Box box,
            SizeConstraints constraints,
            String talkTitle,
            String role,
            String company,
            Presenter presenter) implements Component {

        @Override
        public String kind() {
            return "speaker-card";
        }
    }

    record SpeakerPairCard(
            Box box,
            SizeConstraints constraints,
            String talkTitle,
            List<Presenter> presenters) implements Component {

        @Override
        public String kind() {
            return "speaker-pair-card";
        }
    }

    record PanelCard(
            Box box,
            SizeConstraints constraints,
            String talkTitle,
            List<Presenter> presenters) implements Component {

        @Override
        public String kind() {
            return "panel-card";
        }
    }

    record SponsorStrip(Box box, SizeConstraints constraints, List<String> logos) implements Component {

        @Override
        public String kind() {
            return "sponsor-strip";
        }
    }

    record QrCode(Box box, SizeConstraints constraints, String content, String caption) implements Component {

        @Override
        public String kind() {
            return "qr-code";
        }
    }

    record DateBadge(Box box, SizeConstraints constraints, String date, String time) implements Component {

        @Override
        public String kind() {
            return "date-badge";
        }
    }

    record OrgLogos(Box box, SizeConstraints constraints, String organization, String logo) implements Component {

        @Override
        public String kind() {
            return "org-logos";
        }
    }
}
