package com.gameplatform.gui.render;

import com.gameplatform.core.GameInterface;
import com.gameplatform.core.board.CellState;
import com.gameplatform.gui.input.MoveCommandFactory;
import com.gameplatform.games.minesweeper.MinesweeperGame;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.GridPane;

public class MinesweeperRenderer implements GameRenderer {
    @Override
    public boolean supports(GameInterface game) {
        return game instanceof MinesweeperGame;
    }

    @Override
    public Node render(GameInterface game, GameRenderContext context) {
        MinesweeperGame minesweeperGame = (MinesweeperGame) game;
        GridPane grid = new GridPane();
        grid.setAlignment(Pos.CENTER);

        for (int row = 0; row < minesweeperGame.getSize(); row++) {
            for (int col = 0; col < minesweeperGame.getSize(); col++) {
                grid.add(createCell(minesweeperGame, row, col, context), col, row);
            }
        }
        return grid;
    }

    private Button createCell(MinesweeperGame game, int row, int col, GameRenderContext context) {
        CellState cell = game.getCell(row, col);
        Button button = BoardStyle.textCell(cellText(cell), cellBackground(cell));
        button.setOnMouseClicked(event -> {
            if (game.isGameOver()) {
                context.showMessage("This board is already over.");
                return;
            }
            if (event.getButton() == MouseButton.SECONDARY) {
                context.submitMove(MoveCommandFactory.toggleMineFlag(row, col));
            } else if (event.getButton() == MouseButton.PRIMARY) {
                context.submitMove(MoveCommandFactory.revealMineCell(row, col));
            }
            event.consume();
        });
        return button;
    }

    private String cellText(CellState cell) {
        if (cell.isRevealed()) {
            if (cell.isMine()) {
                return "*";
            }
            int adjacentMines = cell.getAdjacentMines();
            return adjacentMines == 0 ? "" : String.valueOf(adjacentMines);
        }
        return cell.isFlagged() ? "F" : "";
    }

    private String cellBackground(CellState cell) {
        if (cell.isRevealed()) {
            return cell.isMine() ? "#fecaca" : "#e5e7eb";
        }
        if (cell.isFlagged()) {
            return "#fde68a";
        }
        return "#94a3b8";
    }
}


