package com.terminalawakens.util;

import java.util.OptionalInt;

/**
 * Safe parsing of numeric user input.
 */
public final class InputParser {

    private InputParser() {
    }

    /**
     * Parses a whole number typed by the user and checks that it is inside [min, max].
     *
     * @return the number, or an empty result if the input is not a plain
     *         non-negative integer, does not fit in an int, or is out of range
     */
    public static OptionalInt parseInRange(String input, int min, int max) {
        if (input == null) {
            return OptionalInt.empty();
        }

        String trimmed = input.trim();
        if (!trimmed.matches("\\d+")) {
            return OptionalInt.empty();
        }

        try {
            int value = Integer.parseInt(trimmed);
            return (value >= min && value <= max) ? OptionalInt.of(value) : OptionalInt.empty();
        } catch (NumberFormatException e) {
            // Digits only, but too large for an int
            return OptionalInt.empty();
        }
    }
}
