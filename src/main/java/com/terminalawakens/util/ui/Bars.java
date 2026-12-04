package com.terminalawakens.util.ui;

/**
 * Builds text progress bars such as {@code [██████░░░░]}.
 */
public final class Bars {

    private Bars() {
    }

    /**
     * Number of filled cells for the given value. The rule keeps the bar honest:
     * it is only completely full when the value is at the maximum, and only
     * completely empty when the value is zero.
     */
    static int filledCells(int current, int max, int width) {
        if (max <= 0 || current <= 0 || width <= 0) return 0;
        if (current >= max) return width;

        int cells = (int) Math.round((double) current * width / max);
        return Math.max(1, Math.min(width - 1, cells));
    }

    /** The bar without any color. {@code unicode} chooses block characters over # and -. */
    public static String plain(int current, int max, int width, boolean unicode) {
        int filled = filledCells(current, max, width);
        char full = unicode ? '█' : '#';
        char empty = unicode ? '░' : '-';

        return "[" + String.valueOf(full).repeat(filled) + String.valueOf(empty).repeat(Math.max(width, 0) - filled) + "]";
    }
}
