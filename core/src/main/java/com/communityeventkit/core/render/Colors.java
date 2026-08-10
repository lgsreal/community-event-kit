package com.communityeventkit.core.render;

import java.awt.Color;

/** Hex to AWT colour conversion shared by renderers and PDF primitives. */
public final class Colors {

    private Colors() {
    }

    public static Color parse(String hex, Color fallback) {
        if (hex == null || hex.isBlank()) {
            return fallback;
        }
        String value = hex.startsWith("#") ? hex.substring(1) : hex;
        if (value.length() != 6) {
            return fallback;
        }
        try {
            return new Color(Integer.parseInt(value, 16));
        } catch (NumberFormatException e) {
            return fallback;
        }
    }
}
