package com.terminalawakens.util.ui;

/**
 * Text styles for the terminal. Each one is an ANSI "SGR" code.
 */
public enum Style {
    RED("31"),
    GREEN("32"),
    YELLOW("33"),
    BLUE("34"),
    MAGENTA("35"),
    CYAN("36"),
    GRAY("90"),
    BOLD("1"),
    BOLD_RED("1;31"),
    BOLD_GREEN("1;32"),
    BOLD_YELLOW("1;33"),
    BOLD_MAGENTA("1;35"),
    BOLD_CYAN("1;36");

    private final String code;

    Style(String code) {
        this.code = code;
    }

    String code() {
        return code;
    }
}
