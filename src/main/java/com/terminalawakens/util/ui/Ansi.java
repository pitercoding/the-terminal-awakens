package com.terminalawakens.util.ui;

import java.util.Arrays;
import java.util.Map;

/**
 * Applies ANSI colors to text, or leaves the text untouched when colors are off.
 * Colors are off by default; {@code Main} turns them on when the terminal supports them.
 */
public final class Ansi {

    private static final String ESCAPE = "\033[";
    private static final String RESET = "\033[0m";

    private static boolean enabled = false;

    private Ansi() {
    }

    public static void setEnabled(boolean value) {
        enabled = value;
    }

    public static boolean isEnabled() {
        return enabled;
    }

    /** Wraps the text in the style's color codes, or returns it unchanged if colors are off. */
    public static String paint(Style style, String text) {
        if (!enabled) {
            return text;
        }
        return ESCAPE + style.code() + "m" + text + RESET;
    }

    /**
     * Decides whether to use colors. In order of priority:
     * <ol>
     *   <li>{@code --no-color} argument: off</li>
     *   <li>{@code --color} argument: on (for terminals that cannot be detected, such as some IDE consoles)</li>
     *   <li>{@code NO_COLOR} environment variable set to a non-empty value (see no-color.org): off</li>
     *   <li>{@code TERM=dumb}: off</li>
     *   <li>otherwise: on only when the game is running in an interactive terminal</li>
     * </ol>
     */
    public static boolean shouldUseColor(String[] args, Map<String, String> env, boolean interactive) {
        var arguments = Arrays.asList(args);

        if (arguments.contains("--no-color")) return false;
        if (arguments.contains("--color")) return true;

        String noColor = env.get("NO_COLOR");
        if (noColor != null && !noColor.isEmpty()) return false;
        if ("dumb".equals(env.get("TERM"))) return false;

        return interactive;
    }
}
