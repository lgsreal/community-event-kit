package com.communityeventkit.core.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.core.type.TypeReference;
import io.quarkus.elytron.security.common.BcryptUtil;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Per-instance users persisted in {@code data/users.json}. Users are the only
 * state the generator keeps between runs.
 */
public class UserStore {

    private static final ObjectMapper MAPPER = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);

    private final Path file;

    public UserStore(Path dataDir) {
        this.file = dataDir.resolve("users.json");
    }

    public List<User> all() {
        if (!Files.isRegularFile(file)) {
            return List.of();
        }
        try {
            return MAPPER.readValue(Files.readString(file, StandardCharsets.UTF_8),
                    new TypeReference<List<User>>() { });
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot read " + file, e);
        }
    }

    public Optional<User> find(String username) {
        if (username == null) {
            return Optional.empty();
        }
        String normalized = username.trim().toLowerCase(Locale.ROOT);
        return all().stream()
                .filter(user -> user.username().toLowerCase(Locale.ROOT).equals(normalized))
                .findFirst();
    }

    public boolean matches(String username, String password) {
        return find(username)
                .map(user -> password != null && BcryptUtil.matches(password, user.passwordHash()))
                .orElse(false);
    }

    public User add(String username, String plainPassword, String role) {
        User user = new User(username, BcryptUtil.bcryptHash(plainPassword), role);
        List<User> users = new ArrayList<>(all());
        users.removeIf(existing -> existing.username().equalsIgnoreCase(username));
        users.add(user);
        write(users);
        return user;
    }

    public boolean isEmpty() {
        return all().isEmpty();
    }

    private void write(List<User> users) {
        try {
            Files.createDirectories(file.getParent());
            Files.writeString(file, MAPPER.writeValueAsString(users), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot write " + file, e);
        }
    }
}
