package com.gameplatform.gui.input;

public final class CoordinateFormatter {
    private CoordinateFormatter() {
    }

    public static String diskCoordinate(int row, int col) {
        return String.valueOf((char) ('A' + col)) + (row + 1);
    }

    public static String chessCoordinate(int row, int col) {
        return String.valueOf((char) ('a' + col)) + (8 - row);
    }

    public static boolean isInBoard(int row, int col, int size) {
        return row >= 0 && row < size && col >= 0 && col < size;
    }
}


