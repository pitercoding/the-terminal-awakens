package com.terminalawakens.testsupport;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

/**
 * Base class that silences System.out during a test, so the game messages
 * do not flood the build log. Use {@link #capture(Runnable)} to assert on output.
 */
public abstract class QuietTest {

    private PrintStream originalOut;

    @BeforeEach
    protected void silenceOutput() {
        originalOut = System.out;
        System.setOut(new PrintStream(OutputStream.nullOutputStream()));
    }

    @AfterEach
    protected void restoreOutput() {
        System.setOut(originalOut);
    }

    /** Runs the action and returns everything it printed to System.out. */
    protected static String capture(Runnable action) {
        PrintStream previous = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        System.setOut(new PrintStream(buffer, true, StandardCharsets.UTF_8));
        try {
            action.run();
        } finally {
            System.setOut(previous);
        }
        return buffer.toString(StandardCharsets.UTF_8);
    }
}
