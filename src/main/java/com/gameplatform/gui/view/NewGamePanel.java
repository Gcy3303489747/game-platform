package com.gameplatform.gui.view;

import com.gameplatform.gui.app.GuiTheme;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.function.Consumer;

public class NewGamePanel extends VBox {
    public NewGamePanel(List<String> modes, Consumer<String> gameCreator) {
        setSpacing(8);
        setPadding(new Insets(12));
        setStyle(GuiTheme.PANEL_STYLE);
        Label title = new Label("New Game");
        title.setStyle("-fx-font-size: 16; -fx-font-weight: 700;");

        GridPane buttons = new GridPane();
        buttons.setHgap(8);
        buttons.setVgap(8);
        int index = 0;
        for (String mode : modes) {
            Button button = new Button(displayName(mode));
            button.setMaxWidth(Double.MAX_VALUE);
            button.setStyle(GuiTheme.BUTTON_STYLE);
            button.setOnAction(event -> gameCreator.accept(mode));
            buttons.add(button, index % 2, index / 2);
            index++;
        }

        getChildren().addAll(title, buttons);
    }

    private String displayName(String mode) {
        return mode.charAt(0) + mode.substring(1).toLowerCase();
    }
}


