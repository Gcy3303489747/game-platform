package com.gameplatform.gui.view;

import com.gameplatform.core.GameInterface;
import com.gameplatform.gui.app.GuiTheme;
import com.gameplatform.gui.controller.GameLobbyController;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class GameLobbyView extends BorderPane {
    private final GameLobbyController controller;
    private final StatusPanel statusPanel = new StatusPanel();
    private final StackPane boardHost = new StackPane();
    private final GameListPanel gameListPanel;

    public GameLobbyView(GameLobbyController controller) {
        this.controller = controller;
        this.gameListPanel = new GameListPanel(controller::switchBoard, controller::resetBoard, controller::removeBoard);
        buildLayout();
    }

    public void refresh() {
        GameInterface game = controller.getCurrentGame();
        statusPanel.update(game, controller.getCurrentBoardNumber(), controller.getStatusMessage());
        gameListPanel.update(controller.getGameList());

        Node board = controller.renderCurrentBoard();
        boardHost.getChildren().setAll(board);
    }

    private void buildLayout() {
        setStyle(GuiTheme.ROOT_STYLE);
        setPadding(new Insets(16));

        Label heading = new Label("Game Lobby");
        heading.setStyle("-fx-font-size: 26; -fx-font-weight: 800;");
        BorderPane.setMargin(heading, new Insets(0, 0, 12, 0));
        setTop(heading);

        boardHost.setAlignment(Pos.CENTER);
        boardHost.setStyle(GuiTheme.PANEL_STYLE + " -fx-padding: 18;");
        setCenter(boardHost);

        VBox sidebar = new VBox(12);
        sidebar.setPrefWidth(GuiTheme.SIDEBAR_WIDTH);
        sidebar.setMinWidth(GuiTheme.SIDEBAR_WIDTH);

        NewGamePanel newGamePanel = new NewGamePanel(controller.getAvailableModes(), controller::addGame);
        DemoPanel demoPanel = new DemoPanel(controller::runDemo);
        Button quitButton = new Button("Quit");
        quitButton.setMaxWidth(Double.MAX_VALUE);
        quitButton.setStyle(GuiTheme.PRIMARY_BUTTON_STYLE);
        quitButton.setOnAction(event -> controller.quit());

        VBox.setVgrow(gameListPanel, Priority.ALWAYS);
        sidebar.getChildren().addAll(statusPanel, newGamePanel, demoPanel, gameListPanel, quitButton);
        BorderPane.setMargin(sidebar, new Insets(0, 0, 0, 14));
        setRight(sidebar);
    }
}


