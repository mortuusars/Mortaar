package io.github.mortuusars.mortaar.client.resource;

import org.jetbrains.annotations.Nullable;

import java.util.Map;

public class ColorScheme {
    private static Map<String, Integer> colors;

    public static int getColor(String key) {
        return getColorOrDefault(key, 0xFFFF00FF);
    }

    public static int getColorOrDefault(String key, int defaultColor) {
        @Nullable Integer color = colors.get(key);
        return color != null ? color : defaultColor;
    }

    public static void set(Map<String, Integer> map) {
        colors = map;
    }
}
