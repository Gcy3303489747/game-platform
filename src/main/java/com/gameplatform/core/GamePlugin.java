package com.gameplatform.core;

public interface GamePlugin {
    String getMode();

    Class<? extends GameInterface> getGameClass();

    String[] getDemoMoves();

    default boolean isDefaultEnabled() {
        return true;
    }
}

