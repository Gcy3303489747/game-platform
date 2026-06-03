package com.gameplatform.gui.render;

import java.util.function.Consumer;

public class GameRenderContext {
    private final Consumer<String> moveSubmitter;
    private final Consumer<String> messageSink;
    private final Runnable refreshRequester;

    public GameRenderContext(Consumer<String> moveSubmitter, Consumer<String> messageSink, Runnable refreshRequester) {
        this.moveSubmitter = moveSubmitter;
        this.messageSink = messageSink;
        this.refreshRequester = refreshRequester;
    }

    public void submitMove(String command) {
        moveSubmitter.accept(command);
    }

    public void showMessage(String message) {
        messageSink.accept(message);
    }

    public void requestRefresh() {
        refreshRequester.run();
    }
}


