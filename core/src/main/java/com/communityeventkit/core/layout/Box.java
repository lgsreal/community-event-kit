package com.communityeventkit.core.layout;

/** Absolute position and size, in pixels, of a laid-out component. */
public record Box(double x, double y, double width, double height) {

    public Box inset(double amount) {
        return new Box(x + amount, y + amount, width - 2 * amount, height - 2 * amount);
    }

    /** A horizontal band of this box, given as fractions of its height. */
    public Box band(double fromFraction, double toFraction) {
        return new Box(x, y + height * fromFraction, width, height * (toFraction - fromFraction));
    }

    public double centerX() {
        return x + width / 2;
    }

    public double centerY() {
        return y + height / 2;
    }
}
