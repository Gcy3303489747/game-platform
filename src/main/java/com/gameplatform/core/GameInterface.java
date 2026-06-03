package com.gameplatform.core;

public interface GameInterface {
    boolean makeMove(String move);
    boolean isGameOver();
    String getWinner();
    String getMode();
    Object getBoard();
    int getBoardCount();
    boolean hasValidMoves();
    String getStatus();
    String getBoardString();
    String getLastMessage();
    String getPlayerInfo();
    void reset();
}

