package com.terminalawakens.util;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InputParserTest {

    @Test
    void acceptsNumberInsideRange() {
        assertEquals(5, InputParser.parseInRange("5", 0, 9).getAsInt());
    }

    @Test
    void acceptsBoundaries() {
        assertEquals(0, InputParser.parseInRange("0", 0, 99).getAsInt());
        assertEquals(99, InputParser.parseInRange("99", 0, 99).getAsInt());
    }

    @Test
    void ignoresSurroundingWhitespace() {
        assertEquals(7, InputParser.parseInRange("  7 ", 0, 9).getAsInt());
    }

    @Test
    void rejectsNumberOutsideRange() {
        assertTrue(InputParser.parseInRange("100", 0, 99).isEmpty());
        assertTrue(InputParser.parseInRange("0", 1, 99).isEmpty());
    }

    @ParameterizedTest
    @ValueSource(strings = {"abc", "-1", "1.5", "+3", "1 2", "   "})
    void rejectsNonNumericInput(String input) {
        assertTrue(InputParser.parseInRange(input, 0, 99).isEmpty());
    }

    @ParameterizedTest
    @NullAndEmptySource
    void rejectsNullAndEmpty(String input) {
        assertTrue(InputParser.parseInRange(input, 0, 99).isEmpty());
    }

    @ParameterizedTest
    @ValueSource(strings = {"2147483648", "99999999999", "99999999999999999999"})
    void rejectsNumbersThatDoNotFitInAnInt(String input) {
        // Regression: this used to throw NumberFormatException and crash the game
        assertTrue(InputParser.parseInRange(input, 0, Integer.MAX_VALUE).isEmpty());
    }
}
