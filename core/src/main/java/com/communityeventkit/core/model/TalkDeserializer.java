package com.communityeventkit.core.model;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.deser.std.StdDeserializer;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Normalizes the two shapes the {@code speakers:} list accepts into a single
 * {@link Talk}:
 *
 * <pre>
 * - name: Ada            - names: [Ada, Grace]
 *   role: Engineer         photos: [a.png, g.png]
 *   company: ACME          talk:
 *   photo: ada.png           title: Panel on X
 *   talk:
 *     title: Talk on Y
 * </pre>
 */
public class TalkDeserializer extends StdDeserializer<Talk> {

    public TalkDeserializer() {
        super(Talk.class);
    }

    @Override
    public Talk deserialize(JsonParser parser, DeserializationContext context) throws IOException {
        JsonNode node = parser.getCodec().readTree(parser);
        return new Talk(title(node), text(node, "role"), text(node, "company"), presenters(node));
    }

    private static String title(JsonNode node) {
        JsonNode talk = node.get("talk");
        if (talk != null && talk.hasNonNull("title")) {
            return talk.get("title").asText();
        }
        return text(node, "title");
    }

    private static List<Presenter> presenters(JsonNode node) {
        List<Presenter> presenters = new ArrayList<>();
        JsonNode names = node.get("names");
        if (names != null && names.isArray()) {
            JsonNode photos = node.get("photos");
            for (int i = 0; i < names.size(); i++) {
                String photo = photos != null && photos.isArray() && i < photos.size()
                        ? photos.get(i).asText(null)
                        : null;
                presenters.add(new Presenter(names.get(i).asText(), photo));
            }
            return presenters;
        }
        String single = text(node, "name");
        if (single != null) {
            presenters.add(new Presenter(single, text(node, "photo")));
        }
        return presenters;
    }

    private static String text(JsonNode node, String field) {
        JsonNode value = node.get(field);
        return value == null || value.isNull() ? null : value.asText();
    }
}
