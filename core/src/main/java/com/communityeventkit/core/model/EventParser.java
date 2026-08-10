package com.communityeventkit.core.model;

import com.fasterxml.jackson.core.JsonLocation;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/** Reads and validates {@code event.yml} files. */
@ApplicationScoped
public class EventParser {

    private final ObjectMapper mapper;
    private final Validator validator;

    public EventParser() {
        SimpleModule talks = new SimpleModule().addDeserializer(Talk.class, new TalkDeserializer());
        this.mapper = new ObjectMapper(new YAMLFactory())
                .registerModule(new JavaTimeModule())
                .registerModule(talks);
        this.validator = Validation.buildDefaultValidatorFactory().getValidator();
    }

    public Event parse(Path file) {
        try (InputStream in = Files.newInputStream(file)) {
            return parse(in);
        } catch (IOException e) {
            throw new EventValidationException("Cannot read event file " + file, e);
        }
    }

    public Event parse(String yaml) {
        try {
            return validated(mapper.readValue(yaml, Event.class));
        } catch (IOException e) {
            throw new EventValidationException(describe(e), e);
        }
    }

    public Event parse(InputStream in) {
        try {
            return validated(mapper.readValue(in, Event.class));
        } catch (IOException e) {
            throw new EventValidationException(describe(e), e);
        }
    }

    /** Points at the offending line so a malformed file can be corrected. */
    private static String describe(IOException e) {
        if (!(e instanceof JsonProcessingException parsing)) {
            return "Invalid event YAML: " + e.getMessage();
        }
        JsonLocation location = parsing.getLocation();
        String where = location == null
                ? ""
                : " (line " + location.getLineNr() + ", column " + location.getColumnNr() + ")";
        return "Invalid event YAML" + where + ": " + parsing.getOriginalMessage();
    }

    private Event validated(Event event) {
        Set<ConstraintViolation<Event>> violations = validator.validate(event);
        if (violations.isEmpty()) {
            return event;
        }
        List<String> problems = new ArrayList<>();
        for (ConstraintViolation<Event> violation : violations) {
            problems.add(violation.getPropertyPath() + " " + violation.getMessage());
        }
        problems.sort(String::compareTo);
        throw new EventValidationException("Invalid event", problems);
    }
}
