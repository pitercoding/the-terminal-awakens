package com.terminalawakens;

import com.terminalawakens.engine.GameEngine;

import java.util.Random;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        // Single Scanner for the whole game; closed here, where it was created
        try (Scanner scanner = new Scanner(System.in)) {
            GameEngine game = new GameEngine(scanner, new Random());
            game.start();
        }
    }
}
