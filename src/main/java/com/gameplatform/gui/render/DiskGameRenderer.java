package com.gameplatform.gui.render;

import com.gameplatform.core.GameInterface;
import com.gameplatform.core.board.Board;
import com.gameplatform.core.board.Piece;
import com.gameplatform.gui.input.MoveCommandFactory;
import com.gameplatform.games.peace.PeaceGame;
import com.gameplatform.games.reversi.ReversiGame;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

public class DiskGameRenderer implements GameRenderer {
    @Override
    public boolean supports(GameInterface game) {
        return game instanceof PeaceGame || game instanceof ReversiGame;
    }

    @Override
    public Node render(GameInterface game, GameRenderContext context) {
        Board board = (Board) game.getBoard();
        Piece currentPlayer = currentPlayer(game);

        GridPane grid = new GridPane();
        grid.setAlignment(Pos.CENTER);

        for (int row = 0; row < board.getSize(); row++) {
            for (int col = 0; col < board.getSize(); col++) {
                grid.add(createCell(game, board, currentPlayer, row, col, context), col, row);
            }
        }

        VBox box = new VBox(12);
        box.setAlignment(Pos.CENTER);
        box.getChildren().add(grid);
        if (!game.hasValidMoves() && !game.isGameOver()) {
            Button passButton = new Button("Pass");
            passButton.setOnAction(event -> context.submitMove("skip"));
            box.getChildren().add(passButton);
        }
        return box;
    }

    private Node createCell(GameInterface game, Board board, Piece currentPlayer, int row, int col,
                            GameRenderContext context) {
        boolean validMove = isValidMove(game, board, currentPlayer, row, col);
        StackPane cell = BoardStyle.cellBase(validMove ? "#dcfce7" : "#15803d");

        Piece piece = board.getPiece(row, col);
        if (piece == Piece.BLACK || piece == Piece.WHITE) {
            Circle disk = new Circle(20);
            disk.setFill(piece == Piece.BLACK ? Color.web("#111827") : Color.web("#f9fafb"));
            disk.setStroke(Color.web("#111827"));
            cell.getChildren().add(disk);
        } else if (validMove) {
            Circle hint = new Circle(7);
            hint.setFill(Color.web("#22c55e"));
            cell.getChildren().add(hint);
        }

        cell.setOnMouseClicked(event -> {
            if (game.isGameOver()) {
                context.showMessage("This board is already over.");
                return;
            }
            if (!validMove) {
                context.showMessage("Invalid move target.");
                return;
            }
            context.submitMove(MoveCommandFactory.diskMove(row, col));
        });

        return cell;
    }

    private boolean isValidMove(GameInterface game, Board board, Piece currentPlayer, int row, int col) {
        if (game instanceof PeaceGame) {
            return board.isEmpty(row, col);
        }
        return board.isValidMoveStandard(row, col, currentPlayer);
    }

    private Piece currentPlayer(GameInterface game) {
        if (game instanceof PeaceGame) {
            return ((PeaceGame) game).getCurrentPlayer();
        }
        if (game instanceof ReversiGame) {
            return ((ReversiGame) game).getCurrentPlayer();
        }
        return Piece.EMPTY;
    }
}


