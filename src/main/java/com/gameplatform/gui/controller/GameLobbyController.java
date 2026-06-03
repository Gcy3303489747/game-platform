package com.gameplatform.gui.controller;

import com.gameplatform.core.GameException;
import com.gameplatform.core.GameFactory;
import com.gameplatform.core.GameInterface;
import com.gameplatform.core.GameManager;
import com.gameplatform.gui.render.GameRenderContext;
import com.gameplatform.gui.render.GameRenderer;
import com.gameplatform.gui.render.GameRendererRegistry;
import com.gameplatform.gui.view.GameLobbyView;
import javafx.application.Platform;
import javafx.scene.Node;

import java.util.List;

public class GameLobbyController {
    private final GameManager gameManager;
    private final GameRendererRegistry rendererRegistry;
    private GameLobbyView view;
    private String statusMessage = "Ready.";

    public GameLobbyController(GameManager gameManager) {
        this.gameManager = gameManager;
        this.rendererRegistry = GameRendererRegistry.fromPlugins(GameFactory.getPlugins());
    }

    public void attachView(GameLobbyView view) {
        this.view = view;
    }

    public GameInterface getCurrentGame() {
        return gameManager.getCurrentGame();
    }

    public int getCurrentBoardNumber() {
        return gameManager.getCurrentBoardNumber();
    }

    public List<GameManager.GameInfo> getGameList() {
        return gameManager.getGameList();
    }

    public List<String> getAvailableModes() {
        return GameFactory.getAvailableModes();
    }

    public String getStatusMessage() {
        return statusMessage;
    }

    public Node renderCurrentBoard() {
        GameInterface game = getCurrentGame();
        GameRenderer renderer = rendererRegistry.findRenderer(game);
        return renderer.render(game, new GameRenderContext(this::submitMove, this::showMessage, this::refreshView));
    }

    public void switchBoard(int boardNumber) {
        if (gameManager.switchBoard(boardNumber)) {
            statusMessage = "Switched to board " + boardNumber + ".";
        } else {
            statusMessage = "Invalid board number: " + boardNumber;
        }
        refreshView();
    }

    public void addGame(String mode) {
        try {
            int boardNumber = gameManager.addAndSwitchBoard(mode);
            statusMessage = "Created board " + boardNumber + " (" + mode + ").";
        } catch (GameException | IllegalArgumentException e) {
            statusMessage = e.getMessage();
        }
        refreshView();
    }

    public void resetBoard(int boardNumber) {
        if (gameManager.resetBoard(boardNumber)) {
            statusMessage = "Reset board " + boardNumber + ".";
        } else {
            statusMessage = "Invalid board number: " + boardNumber;
        }
        refreshView();
    }

    public void removeBoard(int boardNumber) {
        if (gameManager.removeBoard(boardNumber)) {
            statusMessage = "Removed board " + boardNumber + ".";
        } else {
            statusMessage = "Cannot remove board " + boardNumber + ". At least one board must remain.";
        }
        refreshView();
    }

    public void runDemo() {
        int createdCount = 0;
        for (String mode : GameFactory.getAvailableModes()) {
            try {
                gameManager.addAndSwitchBoard(mode);
                GameInterface demoGame = gameManager.getCurrentGame();
                String[] demoMoves = GameFactory.getPlugin(mode).getDemoMoves();
                for (String move : demoMoves) {
                    demoGame.makeMove(move);
                    if (demoGame.isGameOver()) {
                        break;
                    }
                }
                createdCount++;
            } catch (GameException | IllegalArgumentException e) {
                statusMessage = "Demo failed for " + mode + ": " + e.getMessage();
                refreshView();
                return;
            }
        }
        gameManager.saveGames();
        statusMessage = "Demo created " + createdCount + " boards from registered game plugins.";
        refreshView();
    }

    public void submitMove(String command) {
        GameInterface game = getCurrentGame();
        if (game.isGameOver()) {
            statusMessage = "This board is already over.";
            refreshView();
            return;
        }

        boolean accepted = game.makeMove(command);
        String lastMessage = game.getLastMessage();
        statusMessage = lastMessage == null || lastMessage.isBlank()
                ? (accepted ? "Move accepted." : "Invalid move.")
                : lastMessage;
        if (accepted) {
            gameManager.saveGames();
        }
        refreshView();
    }

    public void passTurn() {
        GameInterface game = getCurrentGame();
        if (game.hasValidMoves()) {
            statusMessage = "Valid moves are available. Pass is not allowed.";
            refreshView();
            return;
        }
        submitMove("skip");
    }

    public void showMessage(String message) {
        statusMessage = message == null ? "" : message;
        refreshView();
    }

    public boolean saveGames() {
        return gameManager.saveGames();
    }

    public void quit() {
        saveGames();
        Platform.exit();
    }

    public void refreshView() {
        if (view != null) {
            view.refresh();
        }
    }
}


