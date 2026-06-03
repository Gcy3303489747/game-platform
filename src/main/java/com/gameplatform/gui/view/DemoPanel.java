package com.gameplatform.gui.view;

import com.gameplatform.gui.app.GuiTheme;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

public class DemoPanel extends VBox {
    public DemoPanel(Runnable demoRunner) {
        setSpacing(8);
        setPadding(new Insets(12));
        setStyle(GuiTheme.PANEL_STYLE);

        Label title = new Label("Demo");
        title.setStyle("-fx-font-size: 16; -fx-font-weight: 700;");

        Button demoButton = new Button("Run Demo");
        demoButton.setMaxWidth(Double.MAX_VALUE);
        demoButton.setStyle(GuiTheme.BUTTON_STYLE);
        demoButton.setOnAction(event -> demoRunner.run());

        getChildren().addAll(title, demoButton);
    }
}


