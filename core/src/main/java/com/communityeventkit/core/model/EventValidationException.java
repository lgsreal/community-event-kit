package com.communityeventkit.core.model;

import java.util.List;

/** Raised when an {@code event.yml} is unreadable or incomplete. */
public class EventValidationException extends RuntimeException {

    private final List<String> problems;

    public EventValidationException(String message, List<String> problems) {
        super(problems.isEmpty() ? message : message + ": " + String.join("; ", problems));
        this.problems = List.copyOf(problems);
    }

    public EventValidationException(String message, Throwable cause) {
        super(message, cause);
        this.problems = List.of();
    }

    public List<String> problems() {
        return problems;
    }
}
