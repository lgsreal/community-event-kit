package com.communityeventkit.core.storage;

import com.communityeventkit.core.certificate.Attendee;
import com.communityeventkit.core.certificate.CertificateConfig;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;

/** Stores config, attendees and uploads under a data directory. */
public class FileStorage implements Storage {

    private static final ObjectMapper MAPPER = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
            .enable(SerializationFeature.INDENT_OUTPUT);

    private final Path dataDir;

    public FileStorage(Path dataDir) {
        this.dataDir = dataDir;
    }

    @Override
    public Optional<CertificateConfig> getConfig() {
        Path file = configPath();
        if (!Files.isRegularFile(file)) {
            return Optional.empty();
        }
        try {
            return Optional.of(MAPPER.readValue(Files.readString(file, StandardCharsets.UTF_8),
                    CertificateConfig.class));
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot read " + file, e);
        }
    }

    @Override
    public void saveConfig(CertificateConfig config) {
        ensureDirectories();
        try {
            Files.writeString(configPath(), MAPPER.writeValueAsString(config), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot save event configuration", e);
        }
    }

    @Override
    public List<Attendee> getAttendees() {
        Path file = attendeesPath();
        if (!Files.isRegularFile(file)) {
            return List.of();
        }
        try {
            return parseAttendees(Files.readString(file, StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot read attendees", e);
        }
    }

    @Override
    public Optional<Attendee> findAttendeeByEmail(String email) {
        if (email == null || email.isBlank()) {
            return Optional.empty();
        }
        String normalized = email.trim().toLowerCase(Locale.ROOT);
        return getAttendees().stream()
                .filter(attendee -> attendee.email().trim().toLowerCase(Locale.ROOT).equals(normalized))
                .findFirst();
    }

    @Override
    public int saveAttendeesCsv(String csv) {
        List<Attendee> attendees = parseAttendees(csv);
        if (attendees.isEmpty()) {
            throw new IllegalArgumentException("No valid attendees found: CSV needs 'name' and 'email' columns");
        }
        ensureDirectories();
        try {
            Files.writeString(attendeesPath(), csv, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot save attendees CSV", e);
        }
        return attendees.size();
    }

    @Override
    public String saveUploadedFile(byte[] content, String fileName) {
        ensureDirectories();
        String extension = extension(fileName);
        String safeName = System.currentTimeMillis() + "-" + Integer.toHexString(java.util.Objects.hash(fileName, content.length)) + extension;
        try {
            Files.write(uploadsDir().resolve(safeName), content);
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot store upload " + fileName, e);
        }
        return "uploads/" + safeName;
    }

    @Override
    public Optional<byte[]> readUploadedFile(String relativePath) {
        if (relativePath == null || relativePath.isBlank()) {
            return Optional.empty();
        }
        Path file = resolve(relativePath);
        if (!Files.isRegularFile(file)) {
            return Optional.empty();
        }
        try {
            return Optional.of(Files.readAllBytes(file));
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot read upload " + relativePath, e);
        }
    }

    @Override
    public Path resolve(String relativePath) {
        Path resolved = dataDir.resolve(relativePath).normalize();
        if (!resolved.startsWith(dataDir.normalize())) {
            throw new IllegalArgumentException("Path escapes the data directory: " + relativePath);
        }
        return resolved;
    }

    private static List<Attendee> parseAttendees(String csv) {
        if (csv == null || csv.isBlank()) {
            return List.of();
        }
        CSVFormat format = CSVFormat.DEFAULT.builder()
                .setHeader()
                .setSkipHeaderRecord(true)
                .setIgnoreSurroundingSpaces(true)
                .setIgnoreEmptyLines(true)
                .setTrim(true)
                .get();
        List<Attendee> attendees = new ArrayList<>();
        try (CSVParser parser = CSVParser.parse(csv, format)) {
            for (CSVRecord record : parser) {
                String name = value(record, "name");
                String email = value(record, "email");
                if (name != null && !name.isBlank() && email != null && !email.isBlank()) {
                    attendees.add(new Attendee(name, email));
                }
            }
        } catch (IOException | IllegalArgumentException e) {
            return List.of();
        }
        return List.copyOf(attendees);
    }

    private static String value(CSVRecord record, String column) {
        return record.isMapped(column) ? record.get(column) : null;
    }

    private static String extension(String fileName) {
        int dot = fileName == null ? -1 : fileName.lastIndexOf('.');
        return dot < 0 ? "" : fileName.substring(dot).toLowerCase(Locale.ROOT);
    }

    private Path configPath() {
        return dataDir.resolve("config.json");
    }

    private Path attendeesPath() {
        return dataDir.resolve("attendees.csv");
    }

    private Path uploadsDir() {
        return dataDir.resolve("uploads");
    }

    private void ensureDirectories() {
        try {
            Files.createDirectories(uploadsDir());
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot create data directory " + dataDir, e);
        }
    }
}
