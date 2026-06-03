package com.gameplatform.gui.view;

import com.gameplatform.core.GameManager;
import com.gameplatform.gui.app.GuiTheme;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.MenuItem;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.function.IntConsumer;

public class GameListPanel extends VBox {
    private final ListView<GameManager.GameInfo> gameListView = new ListView<>();
    private final IntConsumer boardResetter;
    private final IntConsumer boardRemover;
    private boolean refreshing;

    public GameListPanel(IntConsumer boardSelector, IntConsumer boardResetter, IntConsumer boardRemover) {
        this.boardResetter = boardResetter;
        this.boardRemover = boardRemover;
        setSpacing(8);
        setPadding(new Insets(12));
        setStyle(GuiTheme.PANEL_STYLE);
        Label title = new Label("Games");
        title.setStyle("-fx-font-size: 16; -fx-font-weight: 700;");
        gameListView.setCellFactory(list -> new GameInfoCell(boardResetter, boardRemover));
        gameListView.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if (!refreshing && newValue != null) {
                boardSelector.accept(newValue.getNumber());
            }
        });
        VBox.setVgrow(gameListView, Priority.ALWAYS);
        getChildren().addAll(title, gameListView);
    }

    public void update(List<GameManager.GameInfo> games) {
        refreshing = true;
        gameListView.setItems(FXCollections.observableArrayList(games));
        for (GameManager.GameInfo gameInfo : games) {
            if (gameInfo.isCurrent()) {
                gameListView.getSelectionModel().select(gameInfo);
                break;
            }
        }
        refreshing = false;
    }

    private static class GameInfoCell extends ListCell<GameManager.GameInfo> {
        private final IntConsumer boardResetter;
        private final IntConsumer boardRemover;

        private GameInfoCell(IntConsumer boardResetter, IntConsumer boardRemover) {
            this.boardResetter = boardResetter;
            this.boardRemover = boardRemover;
        }

        @Override
        protected void updateItem(GameManager.GameInfo item, boolean empty) {
            super.updateItem(item, empty);
            if (empty || item == null) {
                setText(null);
                setContextMenu(null);
                return;
            }
            String marker = item.isCurrent() ? "> " : "";
            String state = item.isOver() ? "over" : "running";
            setText(marker + item.getNumber() + ". " + item.getMode() + "  [" + state + "]");
            setContextMenu(createContextMenu(item));
        }

        private ContextMenu createContextMenu(GameManager.GameInfo item) {
            MenuItem resetItem = new MenuItem("Reset this game");
            resetItem.setOnAction(event -> boardResetter.accept(item.getNumber()));

            MenuItem removeItem = new MenuItem("Delete this game");
            removeItem.setOnAction(event -> boardRemover.accept(item.getNumber()));

            return new ContextMenu(resetItem, removeItem);
        }
    }
}


