package com.communityeventkit.core.certificate;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.time.LocalDate;
import java.util.List;

/** Everything the certificate portal needs about the event it is serving. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record CertificateConfig(
        String title,
        LocalDate date,
        double durationHours,
        String eventUrl,
        String communityLogoPath,
        String sponsorLogoPath,
        String signerName,
        String signerRole,
        String signaturePath,
        List<EventContent> contents,
        boolean requireCsvCheck,
        String eventKeyword) {

    public CertificateConfig {
        contents = contents == null ? List.of() : List.copyOf(contents);
    }

    public List<EventContent> validContents() {
        return contents.stream()
                .filter(content -> content.title() != null && !content.title().isBlank())
                .toList();
    }

    public boolean matchesKeyword(String candidate) {
        return eventKeyword != null
                && !eventKeyword.isBlank()
                && candidate != null
                && eventKeyword.trim().equalsIgnoreCase(candidate.trim());
    }
}
