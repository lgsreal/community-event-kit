package com.communityeventkit.core.layout;

/** Absolute position and size, in pixels, of a laid-out component. */
public record Box(double x, double y, double width, double height) {

    public Box inset(double amount) {
        return new Box(x + amount, y + amount, width - 2 * amount, height - 2 * amount);
    }

    public double centerX() {
        return x + width / 2;
    }
}
