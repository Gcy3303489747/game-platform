package com.gameplatform.gui.app;

import com.gameplatform.core.GameManager;
import com.gameplatform.gui.controller.GameLobbyController;
import com.gameplatform.gui.view.GameLobbyView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class GamePlatformApplication extends Application {
    public static void launchApp(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        GameManager gameManager = new GameManager(true);
        GameLobbyController controller = new GameLobbyController(gameManager);
        GameLobbyView view = new GameLobbyView(controller);
        controller.attachView(view);

        Scene scene = new Scene(view, 1120, 760);
        stage.setTitle("Othello Game Lobby");
        stage.setScene(scene);
        stage.setMinWidth(980);
        stage.setMinHeight(680);
        stage.setOnCloseRequest(event -> controller.saveGames());
        stage.show();

        controller.refreshView();
    }
}



