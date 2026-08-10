package com.communityeventkit.core.layout;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * How speaker cards are distributed in rows, keyed by talk count. Adding a new
 * rule is a single entry here, so arrangements stay data rather than code.
 */
public record Arrangement(String id, List<Integer> rows) {

    private static final Map<Integer, Arrangement> RULES = Map.of(
            1, new Arrangement("single-large", List.of(1)),
            2, new Arrangement("two-columns", List.of(2)),
            3, new Arrangement("two-plus-one", List.of(2, 1)),
            4, new Arrangement("grid-2x2", List.of(2, 2)),
            5, new Arrangement("three-plus-two", List.of(3, 2)),
            6, new Arrangement("grid-3x2", List.of(3, 3)));

    /** Falls back to rows of three for counts outside the table. */
    public static Arrangement forTalkCount(int count) {
        Arrangement known = RULES.get(count);
        if (known != null) {
            return known;
        }
        List<Integer> rows = new ArrayList<>();
        int remaining = Math.max(count, 0);
        while (remaining > 0) {
            int row = Math.min(3, remaining);
            rows.add(row);
            remaining -= row;
        }
        return new Arrangement("rows-of-three", List.copyOf(rows));
    }

    public int total() {
        return rows.stream().mapToInt(Integer::intValue).sum();
    }
}
