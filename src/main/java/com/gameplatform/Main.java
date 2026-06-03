package com.gameplatform;

import com.gameplatform.console.GameController;
import com.gameplatform.console.UIHandler;
import com.gameplatform.core.GameManager;
import com.gameplatform.gui.JavaFxMain;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        if (args.length > 0 && "--console".equalsIgnoreCase(args[0])) {
            runConsole();
            return;
        }
        JavaFxMain.main(args);
    }

    private static void runConsole() {
        Scanner scanner = new Scanner(System.in);

        System.out.println("Welcome to Game Platform!");
        System.out.println("1. Continue last game");
        System.out.println("2. Start new LAB5 default games");
        System.out.print("Enter your choice (1/2, default 2, quit to exit): ");

        String choice = scanner.nextLine().trim();
        if (choice.equalsIgnoreCase("quit")) {
            return;
        }

        boolean loadSavedGames = choice.equals("1");
        if (!loadSavedGames) {
            GameManager.clearSavedGames();
        }

        UIHandler ui = new UIHandler(scanner);
        GameManager gameManager = new GameManager(loadSavedGames);
        GameController controller = new GameController(ui, gameManager);
        controller.start();
    }
}



