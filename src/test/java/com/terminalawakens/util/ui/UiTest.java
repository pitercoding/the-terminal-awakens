package com.terminalawakens.util.ui;

import com.terminalawakens.testsupport.QuietTest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

class UiTest extends QuietTest {

    @AfterEach
    void reset() {
        Ansi.setEnabled(false);
        Ui.setUnicode(true);
    }

    @Test
    void healthStyleFollowsThresholds() {
        assertEquals(Style.GREEN, Ui.healthStyle(80, 100));
        assertEquals(Style.YELLOW, Ui.healthStyle(50, 100));
        assertEquals(Style.YELLOW, Ui.healthStyle(26, 100));
        assertEquals(Style.RED, Ui.healthStyle(25, 100));
        assertEquals(Style.RED, Ui.healthStyle(0, 0));
    }

    @Test
    void bannerIsCenteredAndHasFixedWidth() {
        Ui.setUnicode(false);
        String banner = Ui.banner("MENU");
        assertEquals(44, banner.length());
        assertTrue(banner.contains(" MENU "));
        assertTrue(banner.startsWith("="));
        assertTrue(banner.endsWith("="));
    }

    @Test
    void outputHasNoEscapeCodesWhenColorIsOff() {
        Ansi.setEnabled(false);
        String out = capture(() -> {
            Ui.header("X");
            Ui.error("bad");
            Ui.damageTaken("ouch");
            Ui.separator();
            Ui.line(Ui.healthBar(5, 10));
        });
        assertFalse(out.contains("\033"));
    }

    @Test
    void outputHasEscapeCodesWhenColorIsOn() {
        Ansi.setEnabled(true);
        String out = capture(() -> Ui.error("bad"));
        assertTrue(out.contains("\033[31mbad\033[0m"));
    }

    @Test
    void resultsAreIndented() {
        String out = capture(() -> Ui.damageDealt("hit"));
        assertEquals("   hit", out.stripTrailing());
    }

    @Test
    void asciiFallbackUsesNoBlockCharacters() {
        Ui.setUnicode(false);
        String out = capture(() -> {
            Ui.separator();
            Ui.header("X");
            Ui.line(Ui.manaBar(5, 10));
        });
        assertTrue(out.chars().allMatch(c -> c < 128));
    }

    @Test
    void widensOnlyEmojisWithVariationSelector() {
        char selector = 0xFE0F;
        assertEquals("X" + selector + "  hit", Ui.widen("X" + selector + " hit"));
        assertEquals("X hit", Ui.widen("X hit"));
        assertEquals("plain text", Ui.widen("plain text"));
    }

    @Test
    void widenAppliesToPrintedMessages() {
        char selector = 0xFE0F;
        String out = capture(() -> Ui.warn("X" + selector + " hit"));
        assertEquals("X" + selector + "  hit", out.stripTrailing());
    }

    @Test
    void canDisplayEmojiDependsOnCharset() {
        assertTrue(Ui.canDisplayEmoji(StandardCharsets.UTF_8));
        assertFalse(Ui.canDisplayEmoji(StandardCharsets.US_ASCII));
        assertFalse(Ui.canDisplayEmoji(Charset.forName("windows-1252")));
    }

    @Test
    void canDisplayBlocksDependsOnCharset() {
        assertTrue(Ui.canDisplayBlocks(StandardCharsets.UTF_8));
        assertFalse(Ui.canDisplayBlocks(StandardCharsets.US_ASCII));
    }
}
