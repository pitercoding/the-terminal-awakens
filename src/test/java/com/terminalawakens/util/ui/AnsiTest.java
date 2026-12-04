package com.terminalawakens.util.ui;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class AnsiTest {

    private static final String[] NO_ARGS = {};

    @AfterEach
    void reset() {
        Ansi.setEnabled(false);
    }

    @Test
    void paintReturnsTextUnchangedWhenDisabled() {
        Ansi.setEnabled(false);
        assertEquals("hello", Ansi.paint(Style.RED, "hello"));
    }

    @Test
    void paintWrapsTextInCodesWhenEnabled() {
        Ansi.setEnabled(true);
        assertEquals("\033[31mhello\033[0m", Ansi.paint(Style.RED, "hello"));
    }

    @Test
    void interactiveTerminalGetsColor() {
        assertTrue(Ansi.shouldUseColor(NO_ARGS, Map.of(), true));
    }

    @Test
    void redirectedOutputGetsNoColor() {
        assertFalse(Ansi.shouldUseColor(NO_ARGS, Map.of(), false));
    }

    @Test
    void noColorVariableTurnsColorOff() {
        assertFalse(Ansi.shouldUseColor(NO_ARGS, Map.of("NO_COLOR", "1"), true));
    }

    @Test
    void emptyNoColorVariableIsIgnored() {
        assertTrue(Ansi.shouldUseColor(NO_ARGS, Map.of("NO_COLOR", ""), true));
    }

    @Test
    void dumbTerminalGetsNoColor() {
        assertFalse(Ansi.shouldUseColor(NO_ARGS, Map.of("TERM", "dumb"), true));
    }

    @Test
    void colorArgumentForcesColorOn() {
        assertTrue(Ansi.shouldUseColor(new String[]{"--color"}, Map.of("NO_COLOR", "1"), false));
    }

    @Test
    void noColorArgumentWinsOverEverything() {
        assertFalse(Ansi.shouldUseColor(new String[]{"--color", "--no-color"}, Map.of(), true));
    }
}
