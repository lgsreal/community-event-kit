package com.communityeventkit.core.certificate;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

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

    private static final String DIGEST = "SHA-256";

    public CertificateConfig {
        contents = contents == null ? List.of() : List.copyOf(contents);
    }

    public List<EventContent> validContents() {
        return contents.stream()
                .filter(content -> content.title() != null && !content.title().isBlank())
                .toList();
    }

    /**
     * Compares the candidate keyword against the configured keyword in
     * constant time to avoid leaking the keyword's value through timing.
     */
    public boolean matchesKeyword(String candidate) {
        if (eventKeyword == null || eventKeyword.isBlank() || candidate == null) {
            return false;
        }
        return MessageDigest.isEqual(digest(eventKeyword), digest(candidate));
    }

    private static byte[] digest(String value) {
        try {
            return MessageDigest.getInstance(DIGEST)
                    .digest(normalize(value).getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Required digest " + DIGEST + " is not available", e);
        }
    }

    private static String normalize(String value) {
        return value.trim().toLowerCase(Locale.ROOT);
    }
}
