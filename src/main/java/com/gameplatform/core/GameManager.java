package com.gameplatform.core;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class GameManager {
    private List<GameInterface> games;
    private int currentBoardIndex;
    private static final String SAVE_FILE = "game_platform_games.sav";

    public GameManager() {
        this(false);
    }

    public GameManager(boolean loadSavedGames) {
        GameFactory.initialize();

        if (loadSavedGames && loadGames()) {
            normalizeLoadedState();
            System.out.println("Loaded saved games.");
        } else {
            createDefaultGames();
        }
    }

    private void createDefaultGames() {
        games = new ArrayList<>();
        for (String mode : GameFactory.getDefaultModes()) {
            games.add(GameFactory.createGame(mode));
        }
        currentBoardIndex = 0;
    }

    private void normalizeLoadedState() {
        if (games == null || games.isEmpty()) {
            createDefaultGames();
            return;
        }

        List<GameInterface> validGames = new ArrayList<>();
        for (GameInterface game : games) {
            if (game != null && GameFactory.isGameAvailable(game.getMode())) {
                validGames.add(game);
            }
        }

        games = validGames;
        if (games.isEmpty()) {
            createDefaultGames();
            return;
        }

        if (currentBoardIndex < 0 || currentBoardIndex >= games.size()) {
            currentBoardIndex = 0;
        }
    }

    public GameInterface getCurrentGame() {
        return games.get(currentBoardIndex);
    }

    public int getCurrentBoardNumber() {
        return currentBoardIndex + 1;
    }

    public int getBoardCount() {
        return games.size();
    }

    public boolean switchBoard(int boardNumber) {
        if (boardNumber >= 1 && boardNumber <= games.size()) {
            currentBoardIndex = boardNumber - 1;
            saveGames();
            return true;
        }
        return false;
    }

    public boolean isCurrentGameOver() {
        return getCurrentGame().isGameOver();
    }

    public int addBoard() {
        games.add(GameFactory.createGame("PEACE"));
        saveGames();
        return games.size();
    }

    public int addBoard(String mode) throws GameException {
        if (!GameFactory.isGameAvailable(mode)) {
            throw new GameException(GameException.ErrorCode.UNKNOWN_GAME, mode);
        }
        games.add(GameFactory.createGame(mode));
        saveGames();
        return games.size();
    }

    public int addAndSwitchBoard(String mode) throws GameException {
        int boardNumber = addBoard(mode);
        currentBoardIndex = boardNumber - 1;
        saveGames();
        return boardNumber;
    }

    public boolean removeBoard(int boardNumber) {
        if (games.size() <= 1) {
            return false;
        }

        if (boardNumber >= 1 && boardNumber <= games.size()) {
            games.remove(boardNumber - 1);
            if (currentBoardIndex >= games.size()) {
                currentBoardIndex = Math.max(0, games.size() - 1);
            }
            saveGames();
            return true;
        }
        return false;
    }

    public boolean resetBoard(int boardNumber) {
        if (boardNumber >= 1 && boardNumber <= games.size()) {
            GameInterface game = games.get(boardNumber - 1);
            game.reset();
            currentBoardIndex = boardNumber - 1;
            saveGames();
            return true;
        }
        return false;
    }

    public List<GameInfo> getGameList() {
        List<GameInfo> gameList = new ArrayList<>();
        for (int i = 0; i < games.size(); i++) {
            GameInterface game = games.get(i);
            gameList.add(new GameInfo(i + 1, game.getMode(), game.isGameOver(), i == currentBoardIndex));
        }
        return gameList;
    }

    public boolean saveGames() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(SAVE_FILE))) {
            oos.writeObject(games);
            oos.writeInt(currentBoardIndex);
            return true;
        } catch (IOException | RuntimeException | Error e) {
            System.out.println("Failed to save games: " + e.getMessage());
            return false;
        }
    }

    @SuppressWarnings("unchecked")
    private boolean loadGames() {
        File saveFile = new File(SAVE_FILE);
        if (!saveFile.exists()) {
            return false;
        }

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(SAVE_FILE))) {
            games = (List<GameInterface>) ois.readObject();
            currentBoardIndex = ois.readInt();
            return true;
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Failed to load games: " + e.getMessage());
            return false;
        }
    }

    public static void clearSavedGames() {
        File saveFile = new File(SAVE_FILE);
        if (saveFile.exists()) {
            if (saveFile.delete()) {
                System.out.println("Saved games cleared.");
            } else {
                System.out.println("Failed to clear saved games.");
            }
        }
    }

    public static class GameInfo {
        private int number;
        private String mode;
        private boolean isOver;
        private boolean isCurrent;

        public GameInfo(int number, String mode, boolean isOver, boolean isCurrent) {
            this.number = number;
            this.mode = mode;
            this.isOver = isOver;
            this.isCurrent = isCurrent;
        }

        public int getNumber() {
            return number;
        }

        public String getMode() {
            return mode;
        }

        public boolean isOver() {
            return isOver;
        }

        public boolean isCurrent() {
            return isCurrent;
        }

        @Override
        public String toString() {
            return (isCurrent ? "> " : "  ") + number + ": " + mode + " (" + (isOver ? "over" : "running") + ")";
        }
    }
}



