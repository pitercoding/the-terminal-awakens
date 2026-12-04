package com.terminalawakens;

import com.terminalawakens.engine.GameEngine;
import com.terminalawakens.util.ui.Ansi;
import com.terminalawakens.util.ui.Ui;

import java.util.Random;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        // Colors: --no-color / --color arguments, NO_COLOR variable, or auto-detection
        Ansi.setEnabled(Ansi.shouldUseColor(args, System.getenv(), System.console() != null));
        // Block characters only if the console encoding can show them
        Ui.setUnicode(Ui.canDisplayBlocks(System.out.charset()));

        // Interactive console that cannot show emojis: tell the player how to fix it
        if (System.console() != null && !Ui.canDisplayEmoji(System.out.charset())) {
            Ui.warn("Your console cannot display emojis (they will show as '?').");
            Ui.warn("Windows: run 'chcp 65001' and start the game again. See the README.");
            Ui.blank();
        }

        // Single Scanner for the whole game; closed here, where it was created
        try (Scanner scanner = new Scanner(System.in)) {
            GameEngine game = new GameEngine(scanner, new Random());
            game.start();
        }
    }
}
