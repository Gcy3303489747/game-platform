package com.gameplatform.gui.view;

import com.gameplatform.core.GameInterface;
import com.gameplatform.core.board.Board;
import com.gameplatform.gui.app.GuiTheme;
import com.gameplatform.games.minesweeper.MinesweeperGame;
import com.gameplatform.games.peace.PeaceGame;
import com.gameplatform.games.reversi.ReversiGame;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

public class StatusPanel extends VBox {
    private final Label titleLabel = new Label();
    private final Label playerLabel = new Label();
    private final Label statusLabel = new Label();
    private final Label detailLabel = new Label();
    private final Label messageLabel = new Label();

    public StatusPanel() {
        setSpacing(6);
        setPadding(new Insets(14));
        setStyle(GuiTheme.PANEL_STYLE);
        titleLabel.setStyle("-fx-font-size: 20; -fx-font-weight: 700;");
        messageLabel.setWrapText(true);
        getChildren().addAll(titleLabel, playerLabel, statusLabel, detailLabel, messageLabel);
    }

    public void update(GameInterface game, int boardNumber, String message) {
        titleLabel.setText("Board " + boardNumber + " - " + game.getMode());
        playerLabel.setText("Player: " + nullToEmpty(game.getPlayerInfo()));
        statusLabel.setText("Status: " + nullToEmpty(game.getStatus()));
        detailLabel.setText(detailText(game));
        messageLabel.setText("Last: " + nullToEmpty(message));
    }

    private String detailText(GameInterface game) {
        if (game instanceof MinesweeperGame) {
            MinesweeperGame minesweeperGame = (MinesweeperGame) game;
            return "Mines: " + minesweeperGame.getMineCount() + "  Flags: " + minesweeperGame.getFlagCount();
        }
        if (game instanceof PeaceGame) {
            return diskCountText(((PeaceGame) game).getBoard());
        }
        if (game instanceof ReversiGame) {
            return diskCountText(((ReversiGame) game).getBoard());
        }
        if (game.isGameOver()) {
            return "Winner: " + nullToEmpty(game.getWinner());
        }
        return "Board: 8x8";
    }

    private String diskCountText(Object boardObject) {
        Board board = (Board) boardObject;
        return "Black: " + board.countPieces(com.gameplatform.core.board.Piece.BLACK)
                + "  White: " + board.countPieces(com.gameplatform.core.board.Piece.WHITE);
    }

    private String nullToEmpty(String value) {
        return value == null ? "" : value;
    }
}


