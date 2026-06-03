package com.gameplatform.core.board;

import java.util.ArrayList;
import java.util.List;
import java.io.Serializable;

public class Board implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final int SIZE = 8;
    private Piece[][] grid;

    public Board() {
        grid = new Piece[SIZE][SIZE];
        initializeBoard();
    }

    private void initializeBoard() {
        for (int i = 0; i < SIZE; i++) {
            for (int j = 0; j < SIZE; j++) {
                grid[i][j] = Piece.EMPTY;
            }
        }

        grid[3][4] = Piece.BLACK;
        grid[4][3] = Piece.BLACK;
        grid[3][3] = Piece.WHITE;
        grid[4][4] = Piece.WHITE;
    }

    public boolean isEmpty(int row, int col) {
        return grid[row][col] == Piece.EMPTY;
    }

    public void placePiece(int row, int col, Piece piece) {
        grid[row][col] = piece;
    }

    public Piece getPiece(int row, int col) {
        return grid[row][col];
    }

    public boolean isFull() {
        for (int i = 0; i < SIZE; i++) {
            for (int j = 0; j < SIZE; j++) {
                if (grid[i][j] == Piece.EMPTY) {
                    return false;
                }
            }
        }
        return true;
    }

    public int getSize() {
        return SIZE;
    }

    public int countPieces(Piece piece) {
        int count = 0;
        for (int i = 0; i < SIZE; i++) {
            for (int j = 0; j < SIZE; j++) {
                if (grid[i][j] == piece) {
                    count++;
                }
            }
        }
        return count;
    }

    public boolean isValidMove(int row, int col, Piece piece) {
        return isEmpty(row, col);
    }

    public boolean isValidMoveStandard(int row, int col, Piece piece) {
        if (!isEmpty(row, col)) {
            return false;
        }

        int[][] directions = {{-1, -1}, {-1, 0}, {-1, 1}, {0, -1}, {0, 1}, {1, -1}, {1, 0}, {1, 1}};
        for (int[] dir : directions) {
            if (hasValidDirection(row, col, piece, dir[0], dir[1])) {
                return true;
            }
        }

        return false;
    }

    private boolean hasValidDirection(int row, int col, Piece piece, int dr, int dc) {
        int r = row + dr;
        int c = col + dc;
        boolean foundOpponent = false;

        while (r >= 0 && r < SIZE && c >= 0 && c < SIZE) {
            Piece currentPiece = grid[r][c];
            if (currentPiece == Piece.EMPTY) {
                return false;
            } else if (currentPiece == piece) {
                return foundOpponent;
            } else {
                foundOpponent = true;
            }
            r += dr;
            c += dc;
        }

        return false;
    }

    public int makeMove(int row, int col, Piece piece) {
        if (!isValidMove(row, col, piece)) {
            return 0;
        }

        grid[row][col] = piece;
        int flippedCount = 0;

        int[][] directions = {{-1, -1}, {-1, 0}, {-1, 1}, {0, -1}, {0, 1}, {1, -1}, {1, 0}, {1, 1}};
        for (int[] dir : directions) {
            flippedCount += flipPieces(row, col, piece, dir[0], dir[1]);
        }

        return flippedCount;
    }

    private int flipPieces(int row, int col, Piece piece, int dr, int dc) {
        int r = row + dr;
        int c = col + dc;
        List<int[]> piecesToFlip = new ArrayList<>();

        while (r >= 0 && r < SIZE && c >= 0 && c < SIZE) {
            Piece currentPiece = grid[r][c];
            if (currentPiece == Piece.EMPTY) {
                return 0;
            } else if (currentPiece == piece) {
                for (int[] pos : piecesToFlip) {
                    grid[pos[0]][pos[1]] = piece;
                }
                return piecesToFlip.size();
            } else {
                piecesToFlip.add(new int[]{r, c});
            }
            r += dr;
            c += dc;
        }

        return 0;
    }

    public List<int[]> getValidMoves(Piece piece) {
        List<int[]> validMoves = new ArrayList<>();

        for (int i = 0; i < SIZE; i++) {
            for (int j = 0; j < SIZE; j++) {
                if (isValidMove(i, j, piece)) {
                    validMoves.add(new int[]{i, j});
                }
            }
        }

        return validMoves;
    }

    public boolean hasValidMoves(Piece piece) {
        return !getValidMoves(piece).isEmpty();
    }
}


