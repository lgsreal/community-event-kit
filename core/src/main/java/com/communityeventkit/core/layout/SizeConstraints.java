package com.communityeventkit.core.layout;

/** What a component would like to occupy, and what it can tolerate. */
public record SizeConstraints(
        double preferredWidth,
        double preferredHeight,
        double minWidth,
        double minHeight,
        double maxWidth,
        double maxHeight,
        Double aspectRatio) {

    public static SizeConstraints of(double width, double height) {
        return new SizeConstraints(width, height, width / 2, height / 2, width * 2, height * 2, null);
    }

    public static SizeConstraints square(double side) {
        return new SizeConstraints(side, side, side / 2, side / 2, side * 2, side * 2, 1.0d);
    }
}
