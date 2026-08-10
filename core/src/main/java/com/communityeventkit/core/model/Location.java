package com.communityeventkit.core.model;

/** Where the event happens. */
public record Location(String name, String address, String city) {

    public String oneLine() {
        return java.util.stream.Stream.of(name, address, city)
                .filter(part -> part != null && !part.isBlank())
                .reduce((a, b) -> a + " - " + b)
                .orElse("");
    }
}
