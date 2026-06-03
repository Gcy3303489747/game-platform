package com.gameplatform.console;

import com.gameplatform.core.GameFactory;
import com.gameplatform.core.GameInterface;
import com.gameplatform.core.GameManager;
import com.gameplatform.core.board.Board;
import com.gameplatform.core.board.Piece;
import com.gameplatform.games.peace.PeaceGame;
import com.gameplatform.games.reversi.ReversiGame;
import com.gameplatform.games.minesweeper.MinesweeperGame;
import com.gameplatform.core.board.CellState;
import com.gameplatform.games.chess.ChessGame;
import com.gameplatform.games.chess.ChessPiece;

import java.util.List;
import java.util.Scanner;

public class UIHandler {
    private Scanner scanner;

    public UIHandler() {
        scanner = new Scanner(System.in);
    }

    public UIHandler(Scanner scanner) {
        this.scanner = scanner;
    }

    public int getBoardCount() {
        System.out.println("Game Platform - Multiple Boards");
        System.out.println("Enter number of boards (default: 3): ");
        String input = scanner.nextLine().trim();
        if (!input.isEmpty()) {
            try {
                int count = Integer.parseInt(input);
                return count > 0 ? count : 3;
            } catch (NumberFormatException e) {
                return 3;
            }
        }
        return 3;
    }

    public String getInput(GameInterface game, int boardCount) {
        System.out.print("Commands: " + buildCommandPrompt(game, boardCount) + " > ");
        return scanner.nextLine().trim().toUpperCase();
    }

    public String getInput(int boardCount) {
        return getInput(null, boardCount);
    }

    public void printBoard(GameInterface game, int currentBoard, List<GameManager.GameInfo> gameList) {
        System.out.println("Current Board: " + currentBoard + " (" + game.getMode() + " mode)");
        
        if (game.getMode().equals("MINESWEEPER")) {
            printMinesweeperBoard((MinesweeperGame) game, currentBoard, gameList);
        } else if (game.getMode().equals("CHESS")) {
            printChessBoard(game, currentBoard, gameList);
        } else {
            printDiskBoard(game, currentBoard, gameList);
        }
    }
    
    private void printDiskBoard(GameInterface game, int currentBoard, List<GameManager.GameInfo> gameList) {
        Board board = (Board) game.getBoard();
        Piece currentPlayer = null;
        int blackCount = 0;
        int whiteCount = 0;
        
        if (game instanceof PeaceGame) {
            PeaceGame peaceGame = (PeaceGame) game;
            currentPlayer = peaceGame.getCurrentPlayer();
            blackCount = peaceGame.getBlackCount();
            whiteCount = peaceGame.getWhiteCount();
        } else if (game instanceof ReversiGame) {
            ReversiGame reversiGame = (ReversiGame) game;
            currentPlayer = reversiGame.getCurrentPlayer();
            blackCount = reversiGame.getBlackCount();
            whiteCount = reversiGame.getWhiteCount();
        }
        
        System.out.println("Current Player: " + currentPlayer.toString().toUpperCase());
        
        if (!game.hasValidMoves()) {
            System.out.println("No valid moves available. Please enter 'pass' to skip turn.");
        }
        
        System.out.println();
        
        int size = board.getSize();
        int boardWidth = size * 2 + 3;
        int statusWidth = 46;
        int gamesWidth = 30;
        
        System.out.printf("%-" + boardWidth + "s %-" + statusWidth + "s %-" + gamesWidth + "s\n", "Board", "Status", "Games");
        
        for (int i = 0; i < boardWidth + statusWidth + gamesWidth + 2; i++) {
            System.out.print("-");
        }
        System.out.println();
        
        System.out.print("   ");
        for (int j = 0; j < size; j++) {
            System.out.print((char) ('A' + j) + " ");
        }
        System.out.printf("  %-" + statusWidth + "s %-" + gamesWidth + "s\n", "", "");
        
        for (int i = 0; i < size; i++) {
            System.out.printf("%2d ", i + 1);
            for (int j = 0; j < size; j++) {
                Piece piece = board.getPiece(i, j);
                if (game.getMode().equals("PEACE")) {
                    if (board.isEmpty(i, j)) {
                        System.out.print(". ");
                    } else {
                        switch (piece) {
                            case BLACK: System.out.print("鈼?"); break;
                            case WHITE: System.out.print("鈼?"); break;
                            case EMPTY: System.out.print("- "); break;
                        }
                    }
                } else {
                    if (board.isValidMoveStandard(i, j, currentPlayer)) {
                        System.out.print("+ ");
                    } else {
                        switch (piece) {
                            case BLACK: System.out.print("鈼?"); break;
                            case WHITE: System.out.print("鈼?"); break;
                            case EMPTY: System.out.print("- "); break;
                        }
                    }
                }
            }
            
            System.out.print("  ");
            System.out.printf("%-" + statusWidth + "s", fit(getStatusLine(game, currentBoard, i, blackCount, whiteCount), statusWidth));
            
            System.out.print(" ");
            if (i < gameList.size()) {
                GameManager.GameInfo gameInfo = gameList.get(i);
                System.out.printf("%-" + gamesWidth + "s", fit(gameInfo.toString(), gamesWidth));
            }
            System.out.println();
        }
        
        for (int i = size; i < gameList.size(); i++) {
            System.out.printf("   %-" + (size * 2) + "s  %-" + statusWidth + "s ", "", "");
            GameManager.GameInfo gameInfo = gameList.get(i);
            System.out.printf("%-" + gamesWidth + "s", fit(gameInfo.toString(), gamesWidth));
            System.out.println();
        }
        
        System.out.println();
    }
    
    private void printMinesweeperBoard(MinesweeperGame game, int currentBoard, List<GameManager.GameInfo> gameList) {
        System.out.println();
        
        int size = game.getSize();
        int boardWidth = size * 2 + 3;
        int statusWidth = 46;
        int gamesWidth = 30;
        
        System.out.printf("%-" + boardWidth + "s %-" + statusWidth + "s %-" + gamesWidth + "s\n", "Board", "Status", "Games");
        
        for (int i = 0; i < boardWidth + statusWidth + gamesWidth + 2; i++) {
            System.out.print("-");
        }
        System.out.println();
        
        System.out.print("   ");
        for (int j = 0; j < size; j++) {
            System.out.print((char) ('A' + j) + " ");
        }
        System.out.printf("  %-" + statusWidth + "s %-" + gamesWidth + "s\n", "", "");
        
        for (int i = 0; i < size; i++) {
            System.out.printf("%2d ", i + 1);
            for (int j = 0; j < size; j++) {
                CellState cell = game.getCell(i, j);
                if (cell.isRevealed()) {
                    if (cell.isMine()) {
                        System.out.print("* ");
                    } else {
                        int count = cell.getAdjacentMines();
                        if (count == 0) {
                            System.out.print(". ");
                        } else {
                            System.out.print(count + " ");
                        }
                    }
                } else if (cell.isFlagged()) {
                    System.out.print("F ");
                } else {
                    System.out.print("# ");
                }
            }
            
            System.out.print("  ");
            System.out.printf("%-" + statusWidth + "s", fit(getStatusLine(game, currentBoard, i, 0, 0), statusWidth));
            
            System.out.print(" ");
            if (i < gameList.size()) {
                GameManager.GameInfo gameInfo = gameList.get(i);
                System.out.printf("%-" + gamesWidth + "s", fit(gameInfo.toString(), gamesWidth));
            }
            System.out.println();
        }
        
        for (int i = size; i < gameList.size(); i++) {
            System.out.printf("   %-" + (size * 2) + "s  %-" + statusWidth + "s ", "", "");
            GameManager.GameInfo gameInfo = gameList.get(i);
            System.out.printf("%-" + gamesWidth + "s", fit(gameInfo.toString(), gamesWidth));
            System.out.println();
        }
        
        System.out.println();
    }
    
    private void printChessBoard(GameInterface game, int currentBoard, List<GameManager.GameInfo> gameList) {
        System.out.println();
        
        int size = 8;
        int boardWidth = size * 2 + 3;
        int statusWidth = 46;
        int gamesWidth = 30;
        ChessGame chessGame = (ChessGame) game;
        
        System.out.printf("%-" + boardWidth + "s %-" + statusWidth + "s %-" + gamesWidth + "s\n", "Board", "Status", "Games");
        
        for (int i = 0; i < boardWidth + statusWidth + gamesWidth + 2; i++) {
            System.out.print("-");
        }
        System.out.println();
        
        System.out.print("   ");
        for (int j = 0; j < size; j++) {
            System.out.print((char) ('A' + j) + " ");
        }
        System.out.printf("  %-" + statusWidth + "s %-" + gamesWidth + "s\n", "", "");
        
        for (int i = 0; i < size; i++) {
            System.out.printf("%2d ", size - i);
            for (int j = 0; j < size; j++) {
                ChessPiece piece = chessGame.getBoard().getPiece(i, j);
                System.out.print(piece.toDisplay() + " ");
            }
            
            System.out.print("  ");
            System.out.printf("%-" + statusWidth + "s", fit(getStatusLine(game, currentBoard, i, 0, 0), statusWidth));
            
            System.out.print(" ");
            if (i < gameList.size()) {
                GameManager.GameInfo gameInfo = gameList.get(i);
                System.out.printf("%-" + gamesWidth + "s", fit(gameInfo.toString(), gamesWidth));
            }
            System.out.println();
        }
        System.out.println("Legend: Black=uppercase (K,Q,R,B,N,P), White=lowercase (k,q,r,b,n,p), empty=.");
        
        for (int i = size; i < gameList.size(); i++) {
            System.out.printf("   %-" + (size * 2) + "s  %-" + statusWidth + "s ", "", "");
            GameManager.GameInfo gameInfo = gameList.get(i);
            System.out.printf("%-" + gamesWidth + "s", fit(gameInfo.toString(), gamesWidth));
            System.out.println();
        }
        
        System.out.println();
    }

    private String getStatusLine(GameInterface game, int currentBoard, int row, int blackCount, int whiteCount) {
        switch (row) {
            case 0:
                return "Game #: " + currentBoard;
            case 1:
                return "Type: " + game.getMode();
            case 2:
                return "Player: " + game.getPlayerInfo();
            case 3:
                return "Mode status: " + game.getStatus();
            case 4:
                return "Last: " + nullToEmpty(game.getLastMessage());
            case 5:
                return getModeDetailLine(game, blackCount, whiteCount);
            case 6:
                return "Commands: " + getCurrentGameCommands(game);
            case 7:
                return "Switch: number, switch N, s N";
            default:
                return "";
        }
    }

    private String getModeDetailLine(GameInterface game, int blackCount, int whiteCount) {
        if (game instanceof MinesweeperGame) {
            MinesweeperGame minesweeperGame = (MinesweeperGame) game;
            if (!minesweeperGame.isMinesGenerated()) {
                return "Mines: " + minesweeperGame.getMineCount() + ", flags: "
                        + minesweeperGame.getFlagCount() + ", first move safe";
            }
            return "Mines: " + minesweeperGame.getMineCount() + ", flags: " + minesweeperGame.getFlagCount();
        }
        if (game instanceof ChessGame) {
            return game.isGameOver() ? "Result: " + game.getWinner() + " wins" : "Board: 8x8";
        }
        return "Black: " + blackCount + ", White: " + whiteCount;
    }

    private String buildCommandPrompt(GameInterface game, int boardCount) {
        String currentCommands = game == null ? "current game move" : getCurrentGameCommands(game);
        return currentCommands
                + " | switch: 1-" + boardCount + ", switch N, s N"
                + " | add: " + String.join("/", GameFactory.getAvailableModes()).toLowerCase()
                + " | demo | quit";
    }

    private String getCurrentGameCommands(GameInterface game) {
        if (game == null) {
            return "move";
        }

        switch (game.getMode()) {
            case "PEACE":
                return "D4-style move; pass when no moves";
            case "REVERSI":
                return "D4-style move; pass when no moves";
            case "MINESWEEPER":
                return "1a/a1 reveal; f 1a or flag 1a";
            case "CHESS":
                return "m 1a 2a or move 1a 2a [promote Q/R/B/N]";
            default:
                return "move";
        }
    }

    private String nullToEmpty(String value) {
        return value == null ? "" : value;
    }

    private String fit(String value, int width) {
        String text = nullToEmpty(value);
        if (text.length() <= width) {
            return text;
        }
        if (width <= 3) {
            return text.substring(0, width);
        }
        return text.substring(0, width - 3) + "...";
    }

    public void printGameStatus(GameInterface game) {
    }

    public void printGameOverMessage(GameInterface game, int boardNumber) {
        String winner = game.getWinner();
        System.out.println("Game over on Board " + boardNumber + "!");
        if (game.getMode().equals("MINESWEEPER")) {
            System.out.println(winner);
        } else if (game.getMode().equals("CHESS")) {
            System.out.println(winner + " captures the King!");
        } else if (winner.equals("Draw")) {
            System.out.println("It's a draw!");
        } else {
            int blackCount = 0;
            int whiteCount = 0;
            
            if (game instanceof PeaceGame) {
                PeaceGame peaceGame = (PeaceGame) game;
                blackCount = peaceGame.getBlackCount();
                whiteCount = peaceGame.getWhiteCount();
            } else if (game instanceof ReversiGame) {
                ReversiGame reversiGame = (ReversiGame) game;
                blackCount = reversiGame.getBlackCount();
                whiteCount = reversiGame.getWhiteCount();
            }
            
            System.out.println(winner + " wins!");
            System.out.println("Final score: Black: " + blackCount + "  White: " + whiteCount);
        }
        System.out.println();
    }

    public void printMessage(String message) {
        System.out.println(message);
        System.out.println();
    }

    public void close() {
        scanner.close();
    }
}




