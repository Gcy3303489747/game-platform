package com.gameplatform.gui.input;

public final class MoveCommandFactory {
    private MoveCommandFactory() {
    }

    public static String diskMove(int row, int col) {
        return CoordinateFormatter.diskCoordinate(row, col);
    }

    public static String revealMineCell(int row, int col) {
        return CoordinateFormatter.diskCoordinate(row, col);
    }

    public static String toggleMineFlag(int row, int col) {
        return "F " + CoordinateFormatter.diskCoordinate(row, col);
    }

    public static String chessMove(int fromRow, int fromCol, int toRow, int toCol) {
        return "m " + CoordinateFormatter.chessCoordinate(fromRow, fromCol)
                + " " + CoordinateFormatter.chessCoordinate(toRow, toCol);
    }
}


