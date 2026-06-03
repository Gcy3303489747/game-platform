package com.gameplatform.console;

import com.gameplatform.core.GameFactory;
import com.gameplatform.core.GameInterface;
import com.gameplatform.core.GameManager;
import com.gameplatform.core.board.Board;
import com.gameplatform.core.board.Piece;
import com.gameplatform.games.peace.PeaceGame;
import com.gameplatform.games.reversi.ReversiGame;

public class GameController {
    private UIHandler ui;
    private GameManager gameManager;

    public GameController(UIHandler ui, GameManager gameManager) {
        this.ui = ui;
        this.gameManager = gameManager;
    }

    public void start() {
        for (GameManager.GameInfo gameInfo : gameManager.getGameList()) {
            System.out.println("Board " + gameInfo.getNumber() + " initialized (" + gameInfo.getMode() + " mode).");
        }
        System.out.println();

        while (true) {
            GameInterface currentGame = gameManager.getCurrentGame();
            int currentBoardNumber = gameManager.getCurrentBoardNumber();

            ui.printBoard(currentGame, currentBoardNumber, gameManager.getGameList());

            if (gameManager.isCurrentGameOver()) {
                ui.printGameOverMessage(currentGame, currentBoardNumber);
            }

            String input = ui.getInput(currentGame, gameManager.getBoardCount());

            if (handleInput(input)) {
                break;
            }
        }

        ui.close();
    }

    private boolean handleInput(String input) {
        if (input.equals("QUIT")) {
            if (gameManager.saveGames()) {
                ui.printMessage("Game quit. Games saved.");
            } else {
                ui.printMessage("Game quit. Save failed.");
            }
            return true;
        }

        if (input.startsWith("DEMO")) {
            runDemo();
            return false;
        }

        if (input.startsWith("SWITCH ") || input.startsWith("S ")) {
            String[] parts = input.split(" ");
            if (parts.length == 2) {
                try {
                    int boardNum = Integer.parseInt(parts[1]);
                    if (gameManager.switchBoard(boardNum)) {
                        ui.printMessage("Switched to board " + boardNum + ".");
                        return false;
                    }
                } catch (NumberFormatException e) {
                }
            }
        } else {
            try {
                int boardNum = Integer.parseInt(input);
                if (gameManager.switchBoard(boardNum)) {
                    ui.printMessage("Switched to board " + boardNum + ".");
                    return false;
                }
            } catch (NumberFormatException e) {
            }
        }

        if (input.equals("ADD")) {
            int newBoardNum = gameManager.addBoard();
            ui.printMessage("Added board " + newBoardNum + " (PEACE mode).");
            return false;
        }

        if (input.equals("REMOVE")) {
            int currentBoardNum = gameManager.getCurrentBoardNumber();
            if (gameManager.removeBoard(currentBoardNum)) {
                ui.printMessage("Removed board " + currentBoardNum + ".");
            } else {
                ui.printMessage("Cannot remove board. Minimum 1 board required.");
            }
            return false;
        }

        if (GameFactory.isGameAvailable(input)) {
            int newBoardNum = gameManager.addBoard(input);
            ui.printMessage("Added board " + newBoardNum + " (" + input + " mode).");
            return false;
        }

        if (input.equals("PASS")) {
            GameInterface currentGame = gameManager.getCurrentGame();
            if (!currentGame.hasValidMoves()) {
                currentGame.makeMove("skip");
                ui.printMessage("Turn skipped. Next player's turn.");
            } else {
                ui.printMessage("You have valid moves. Cannot pass.");
            }
            return false;
        }

        GameInterface currentGame = gameManager.getCurrentGame();
        if (gameManager.isCurrentGameOver()) {
            if (currentGame.getMode().equals("CHESS") && (input.startsWith("M ") || input.startsWith("MOVE "))) {
                ui.printMessage("This chess game is already over.");
            } else {
                ui.printMessage("This board is already game over. Please switch to another board or quit.");
            }
            return false;
        }

        if (currentGame.makeMove(input)) {
            ui.printMessage(currentGame.getLastMessage());
            gameManager.saveGames();
        } else {
            if (currentGame.getMode().equals("MINESWEEPER")) {
                if (input.startsWith("F ") || input.startsWith("FLAG ")) {
                    ui.printMessage("Invalid flag operation. Please use format 'f 1a' or 'flag a1'.");
                } else {
                    ui.printMessage("Invalid move. Please enter a valid coordinate like '1a' or 'a1'.");
                }
            } else if (currentGame.getMode().equals("CHESS")) {
                ui.printMessage("Invalid move: " + currentGame.getLastMessage());
            } else {
                if (input.length() < 2) {
                    ui.printMessage("Invalid input format. Please enter in format like 'D4'.");
                } else {
                    char colChar = input.charAt(0);
                    int col = colChar - 'A';
                    if (col < 0 || col >= 8) {
                        ui.printMessage("Invalid column. Please use letters A-H.");
                    } else {
                        try {
                            int row = Integer.parseInt(input.substring(1)) - 1;
                            if (row < 0 || row >= 8) {
                                ui.printMessage("Invalid row. Please use numbers 1-8.");
                            } else {
                                Board board = (Board) currentGame.getBoard();
                                Piece currentPlayer = null;
                                if (currentGame instanceof PeaceGame) {
                                    currentPlayer = ((PeaceGame) currentGame).getCurrentPlayer();
                                } else if (currentGame instanceof ReversiGame) {
                                    currentPlayer = ((ReversiGame) currentGame).getCurrentPlayer();
                                }
                                if (!board.isEmpty(row, col)) {
                                    ui.printMessage("Invalid move. The position is not empty.");
                                } else if (!board.isValidMove(row, col, currentPlayer)) {
                                    ui.printMessage("Invalid move. No valid flip available.");
                                } else {
                                    ui.printMessage("Invalid move. Please try again.");
                                }
                            }
                        } catch (NumberFormatException e) {
                            ui.printMessage("Invalid input format. Please enter a number after the letter.");
                        }
                    }
                }
            }
        }

        return false;
    }

    private void runDemo() {
        System.out.println("\n=== Demo Mode Started ===");
        System.out.println("Demonstrating each registered game mode in order...\n");

        for (String mode : GameFactory.getAvailableModes()) {
            GameInterface game = GameFactory.createGame(mode);
            
            System.out.println("=== Demo for " + game.getMode() + " ===");
            System.out.println(game.getBoardString());
            
            runPluginDemo(game, GameFactory.getPlugin(mode).getDemoMoves());
            
            System.out.println();
        }

        System.out.println("=== Demo Mode Completed ===");
    }

    private void runPluginDemo(GameInterface game, String[] demoMoves) {
        for (String move : demoMoves) {
            boolean accepted = game.makeMove(move);
            System.out.println("Move: " + move);
            System.out.println(game.getLastMessage());
            if (!accepted) {
                System.out.println("Demo move was rejected; continuing to next scripted move.");
            }
            System.out.println(game.getBoardString());
            if (game.isGameOver()) {
                break;
            }
        }
    }
}



