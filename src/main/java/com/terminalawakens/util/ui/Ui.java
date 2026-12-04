package com.terminalawakens.util.ui;

import java.nio.charset.Charset;

/**
 * Everything the game prints goes through here, so spacing, colors and bars stay
 * consistent. Messages are printed to {@code System.out}.
 *
 * <p>Color meaning: red = damage taken and errors, green = damage dealt, healing and
 * success, blue = mana, yellow = gold and warnings, magenta = XP and level ups,
 * gray = story text.
 */
public final class Ui {

    private static final int WIDTH = 44;
    private static final int BAR_WIDTH = 10;
    private static final String INDENT = "   ";

    // Emojis followed by U+FE0F (such as the crossed swords) are drawn one column wide by
    // many terminals, so the next space looks swallowed. One extra space fixes it.
    private static final String VARIATION_SELECTOR = String.valueOf((char) 0xFE0F);

    private static boolean unicode = true;

    private Ui() {
    }

    // ---------- Terminal capabilities ----------

    /** Use block characters (true) or plain ASCII (false) for bars and lines. */
    public static void setUnicode(boolean value) {
        unicode = value;
    }

    public static boolean isUnicode() {
        return unicode;
    }

    /** True if the charset can print the box and block characters used by the interface. */
    public static boolean canDisplayBlocks(Charset charset) {
        var encoder = charset.newEncoder();
        return encoder.canEncode('█') && encoder.canEncode('░')
                && encoder.canEncode('═') && encoder.canEncode('─');
    }

    /** True if the charset can print emojis (needs a UTF-8 console on Windows). */
    public static boolean canDisplayEmoji(Charset charset) {
        return charset.newEncoder().canEncode("🎁");
    }

    // ---------- Layout ----------

    public static void blank() {
        System.out.println();
    }

    public static void line(String text) {
        System.out.println(widen(text));
    }

    /** Adds a space after emojis that terminals draw too narrow. */
    static String widen(String text) {
        return text.replace(VARIATION_SELECTOR + " ", VARIATION_SELECTOR + "  ");
    }

    /** A blank line followed by a centered title between lines, for example "====== MENU ======". */
    public static void header(String title) {
        blank();
        System.out.println(Ansi.paint(Style.BOLD_CYAN, banner(title)));
    }

    public static void separator() {
        char c = unicode ? '─' : '-';
        System.out.println(Ansi.paint(Style.GRAY, String.valueOf(c).repeat(WIDTH)));
    }

    /** The title line without colors. */
    static String banner(String title) {
        String text = " " + title + " ";
        int total = Math.max(WIDTH - text.length(), 4);
        int left = total / 2;
        int right = total - left;
        String fill = String.valueOf(unicode ? '═' : '=');

        return fill.repeat(left) + text + fill.repeat(right);
    }

    // ---------- Messages ----------

    public static void say(Style style, String text) {
        System.out.println(Ansi.paint(style, widen(text)));
    }

    public static void action(String text) {
        say(Style.BOLD, text);
    }

    public static void success(String text) {
        say(Style.GREEN, text);
    }

    public static void warn(String text) {
        say(Style.YELLOW, text);
    }

    public static void error(String text) {
        say(Style.RED, text);
    }

    public static void story(String text) {
        say(Style.GRAY, text);
    }

    public static void gold(String text) {
        say(Style.YELLOW, text);
    }

    public static void xp(String text) {
        say(Style.MAGENTA, text);
    }

    public static void levelUp(String text) {
        say(Style.BOLD_MAGENTA, text);
    }

    public static void victory(String text) {
        say(Style.BOLD_GREEN, text);
    }

    // Results of an action are indented under it

    public static void damageDealt(String text) {
        say(Style.GREEN, INDENT + text);
    }

    public static void damageTaken(String text) {
        say(Style.RED, INDENT + text);
    }

    public static void heal(String text) {
        say(Style.GREEN, INDENT + text);
    }

    public static void manaGain(String text) {
        say(Style.BLUE, INDENT + text);
    }

    // ---------- Bars ----------

    public static String bar(int current, int max, Style style) {
        return Ansi.paint(style, Bars.plain(current, max, BAR_WIDTH, unicode));
    }

    /** Health bar: green while healthy, yellow below half, red below a quarter. */
    public static String healthBar(int current, int max) {
        return bar(current, max, healthStyle(current, max));
    }

    public static String manaBar(int current, int max) {
        return bar(current, max, Style.BLUE);
    }

    public static String xpBar(int current, int max) {
        return bar(current, max, Style.MAGENTA);
    }

    static Style healthStyle(int current, int max) {
        if (max <= 0) return Style.RED;

        double ratio = (double) current / max;
        if (ratio > 0.5) return Style.GREEN;
        if (ratio > 0.25) return Style.YELLOW;
        return Style.RED;
    }
}
