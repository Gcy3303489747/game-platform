package com.gameplatform.core.board;

import java.io.Serializable;
import java.util.function.Supplier;

public class GridBoard<T> implements GenericBoard<T>, Serializable {
    private static final long serialVersionUID = 1L;
    private T[][] grid;
    private int size;

    public GridBoard(int size, T defaultValue) {
        this.size = size;
        grid = (T[][]) new Object[size][size];
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                grid[i][j] = defaultValue;
            }
        }
    }

    public GridBoard(int size, Supplier<T> defaultValueSupplier) {
        this.size = size;
        grid = (T[][]) new Object[size][size];
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                grid[i][j] = defaultValueSupplier.get();
            }
        }
    }

    @Override
    public int getSize() {
        return size;
    }

    @Override
    public T getCell(int row, int col) {
        if (!isValidPosition(row, col)) {
            return null;
        }
        return grid[row][col];
    }

    @Override
    public void setCell(int row, int col, T value) {
        if (isValidPosition(row, col)) {
            grid[row][col] = value;
        }
    }

    @Override
    public boolean isValidPosition(int row, int col) {
        return row >= 0 && row < size && col >= 0 && col < size;
    }

    public boolean isEmpty(int row, int col) {
        return grid[row][col] == null;
    }

    public void fill(T value) {
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                grid[i][j] = value;
            }
        }
    }
}


