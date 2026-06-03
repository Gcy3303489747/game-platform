package com.gameplatform.games.peace;

import com.gameplatform.core.GameInterface;
import com.gameplatform.core.board.Board;
import com.gameplatform.core.board.Piece;

import java.io.Serializable;
import java.util.List;

public class PeaceGame implements GameInterface, Serializable {
    private static final long serialVersionUID = 1L;
    private Board board;
    private Piece currentPlayer;
    private static final String MODE = "PEACE";
    private String lastMessage;

    public PeaceGame() {
        board = new Board();
        currentPlayer = Piece.BLACK;
        lastMessage = "Black's turn";
    }

    @Override
    public boolean makeMove(String move) {
        if (move == null) {
            return false;
        }

        if (move.equals("skip")) {
            switchPlayer();
            while (!hasValidMoves() && !isGameOver()) {
                switchPlayer();
            }
            lastMessage = "Turn skipped";
            return true;
        }

        if (move.length() < 2) {
            lastMessage = "Invalid move format";
            return false;
        }

        char colChar = move.charAt(0);
        int col = colChar - 'A';

        if (col < 0 || col >= 8) {
            lastMessage = "Invalid column";
            return false;
        }

        try {
            int row = Integer.parseInt(move.substring(1)) - 1;
            if (row < 0 || row >= 8) {
                lastMessage = "Invalid row";
                return false;
            }

            if (!board.isEmpty(row, col)) {
                lastMessage = "Position not empty";
                return false;
            }

            return makeMove(row, col);
        } catch (NumberFormatException e) {
            lastMessage = "Invalid number format";
            return false;
        }
    }

    private boolean makeMove(int row, int col) {
        if (row < 0 || row >= 8 || col < 0 || col >= 8) {
            return false;
        }

        boolean isValid = board.isEmpty(row, col);

        if (isValid) {
            board.makeMove(row, col, currentPlayer);
            lastMessage = currentPlayer + " moves to " + (char)('A' + col) + (row + 1);
            switchPlayer();
            while (!hasValidMoves() && !isGameOver()) {
                switchPlayer();
            }
            return true;
        }

        return false;
    }

    private void switchPlayer() {
        currentPlayer = (currentPlayer == Piece.BLACK) ? Piece.WHITE : Piece.BLACK;
    }

    @Override
    public boolean isGameOver() {
        return board.isFull() || (!hasValidMoves());
    }

    @Override
    public String getWinner() {
        if (!isGameOver()) {
            return null;
        }

        int blackCount = board.countPieces(Piece.BLACK);
        int whiteCount = board.countPieces(Piece.WHITE);

        if (blackCount > whiteCount) {
            return "Black";
        } else if (whiteCount > blackCount) {
            return "White";
        } else {
            return "Draw";
        }
    }

    @Override
    public String getMode() {
        return MODE;
    }

    @Override
    public Object getBoard() {
        return board;
    }

    @Override
    public int getBoardCount() {
        return 1;
    }

    @Override
    public boolean hasValidMoves() {
        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                if (board.isEmpty(i, j)) {
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    public String getStatus() {
        if (isGameOver()) {
            return "Game Over - " + getWinner() + " wins";
        }
        return currentPlayer + "'s turn";
    }

    @Override
    public String getBoardString() {
        StringBuilder sb = new StringBuilder();
        sb.append("  A B C D E F G H\n");
        for (int i = 0; i < 8; i++) {
            sb.append((i + 1) + " ");
            for (int j = 0; j < 8; j++) {
                Piece piece = board.getPiece(i, j);
                if (piece == Piece.BLACK) {
                    sb.append("鈼?");
                } else if (piece == Piece.WHITE) {
                    sb.append("鈼?");
                } else {
                    sb.append(". ");
                }
            }
            sb.append("\n");
        }
        return sb.toString();
    }

    @Override
    public String getLastMessage() {
        return lastMessage;
    }

    @Override
    public String getPlayerInfo() {
        return currentPlayer.toString();
    }

    @Override
    public void reset() {
        board = new Board();
        currentPlayer = Piece.BLACK;
        lastMessage = "Black's turn";
    }

    public Piece getCurrentPlayer() {
        return currentPlayer;
    }

    public int getBlackCount() {
        return board.countPieces(Piece.BLACK);
    }

    public int getWhiteCount() {
        return board.countPieces(Piece.WHITE);
    }

    public List<int[]> getValidMoves() {
        return board.getValidMoves(currentPlayer);
    }
}


