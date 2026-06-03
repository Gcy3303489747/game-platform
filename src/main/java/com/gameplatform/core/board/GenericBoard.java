package com.gameplatform.core.board;

public interface GenericBoard<T> {
    int getSize();
    T getCell(int row, int col);
    void setCell(int row, int col, T value);
    boolean isValidPosition(int row, int col);
}

