package com.gameplatform.gui.render;

import com.gameplatform.gui.app.GuiTheme;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;

public final class BoardStyle {
    private BoardStyle() {
    }

    public static StackPane cellBase(String background) {
        StackPane cell = new StackPane();
        cell.setMinSize(GuiTheme.CELL_SIZE, GuiTheme.CELL_SIZE);
        cell.setPrefSize(GuiTheme.CELL_SIZE, GuiTheme.CELL_SIZE);
        cell.setMaxSize(GuiTheme.CELL_SIZE, GuiTheme.CELL_SIZE);
        cell.setStyle("-fx-background-color: " + background + "; -fx-border-color: #d5dbe5;");
        return cell;
    }

    public static Button textCell(String text, String background) {
        Button button = new Button(text);
        button.setMinSize(GuiTheme.CELL_SIZE, GuiTheme.CELL_SIZE);
        button.setPrefSize(GuiTheme.CELL_SIZE, GuiTheme.CELL_SIZE);
        button.setMaxSize(GuiTheme.CELL_SIZE, GuiTheme.CELL_SIZE);
        button.setStyle("-fx-background-color: " + background + "; -fx-border-color: #d5dbe5;"
                + " -fx-font-size: 18; -fx-font-weight: 700;");
        return button;
    }

    public static String chessSquare(int row, int col, boolean selected) {
        if (selected) {
            return "#facc15";
        }
        return (row + col) % 2 == 0 ? "#f0d9b5" : "#b58863";
    }
}


