package com.communityeventkit.core.layout;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import java.io.IOException;
import java.io.UncheckedIOException;

/** {@code layout.json} round-tripping, the seam between planner and renderer. */
public final class LayoutJson {

    private static final ObjectMapper MAPPER = new ObjectMapper()
            .enable(SerializationFeature.INDENT_OUTPUT);

    private LayoutJson() {
    }

    public static String write(LayoutPlan plan) {
        try {
            return MAPPER.writeValueAsString(plan);
        } catch (JsonProcessingException e) {
            throw new UncheckedIOException("Cannot serialize layout plan", e);
        }
    }

    public static LayoutPlan read(String json) {
        try {
            return MAPPER.readValue(json, LayoutPlan.class);
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot read layout plan", e);
        }
    }
}
