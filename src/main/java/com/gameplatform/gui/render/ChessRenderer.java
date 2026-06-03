package com.gameplatform.gui.render;

import com.gameplatform.core.GameInterface;
import com.gameplatform.games.chess.ChessGame;
import com.gameplatform.games.chess.ChessPiece;
import com.gameplatform.gui.input.MoveCommandFactory;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.layout.GridPane;

public class ChessRenderer implements GameRenderer {
    private GameInterface selectedGame;
    private int selectedRow = -1;
    private int selectedCol = -1;

    @Override
    public boolean supports(GameInterface game) {
        return game instanceof ChessGame;
    }

    @Override
    public Node render(GameInterface game, GameRenderContext context) {
        if (selectedGame != game) {
            clearSelection();
            selectedGame = game;
        }

        ChessGame chessGame = (ChessGame) game;
        GridPane grid = new GridPane();
        grid.setAlignment(Pos.CENTER);

        for (int row = 0; row < chessGame.getBoard().getSize(); row++) {
            for (int col = 0; col < chessGame.getBoard().getSize(); col++) {
                grid.add(createCell(chessGame, row, col, context), col, row);
            }
        }
        return grid;
    }

    private Button createCell(ChessGame game, int row, int col, GameRenderContext context) {
        boolean selected = row == selectedRow && col == selectedCol;
        ChessPiece piece = game.getBoard().getPiece(row, col);
        Button button = BoardStyle.textCell(piece == null ? "" : piece.toDisplay(), BoardStyle.chessSquare(row, col, selected));
        button.setOnMouseClicked(event -> handleClick(game, row, col, context));
        return button;
    }

    private void handleClick(ChessGame game, int row, int col, GameRenderContext context) {
        if (game.isGameOver()) {
            context.showMessage("This board is already over.");
            return;
        }

        ChessPiece piece = game.getBoard().getPiece(row, col);
        if (selectedRow < 0 || selectedCol < 0) {
            if (piece == null || piece.isEmpty()) {
                context.showMessage("Select a chess piece first.");
                return;
            }
            selectedRow = row;
            selectedCol = col;
            context.requestRefresh();
            return;
        }

        if (selectedRow == row && selectedCol == col) {
            clearSelection();
            context.showMessage("Selection cleared.");
            return;
        }

        String command = MoveCommandFactory.chessMove(selectedRow, selectedCol, row, col);
        clearSelection();
        context.submitMove(command);
    }

    private void clearSelection() {
        selectedRow = -1;
        selectedCol = -1;
    }
}


