package com.communityeventkit.core.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.List;

/** The single source of truth parsed from {@code event.yml}. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record Event(
        @NotBlank String title,
        @NotNull LocalDate date,
        String time,
        Location location,
        Registration registration,
        Branding branding,
        @JsonProperty("speakers") @NotEmpty @Valid List<Talk> talks) {

    public Event {
        talks = talks == null ? List.of() : List.copyOf(talks);
    }

    public String organization() {
        return branding == null ? "" : branding.organization();
    }

    public String registrationUrl() {
        return registration == null ? null : registration.url();
    }

    public String themeName() {
        return branding == null ? "minimal" : branding.themeOrDefault();
    }
}
