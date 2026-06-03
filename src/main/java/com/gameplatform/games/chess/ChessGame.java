package com.gameplatform.games.chess;

import com.gameplatform.core.GameInterface;

import java.io.Serializable;

public class ChessGame implements GameInterface, Serializable {
    private static final long serialVersionUID = 1L;

    private ChessBoard board;
    private boolean isWhiteTurn;
    private boolean gameOver;
    private String winner;
    private String lastMessage;

    public ChessGame() {
        board = new ChessBoard();
        isWhiteTurn = true;
        gameOver = false;
        winner = null;
        lastMessage = "White's turn";
    }

    @Override
    public String getMode() {
        return "CHESS";
    }

    @Override
    public boolean makeMove(String move) {
        String normalizedMove = move == null ? "" : move.trim();
        if (gameOver) {
            String[] endedParts = normalizedMove.split("\\s+");
            if (endedParts.length > 0 && isMoveCommand(endedParts[0])) {
                lastMessage = "This chess game is already over.";
            } else {
                lastMessage = "Game over - " + winner + " wins.";
            }
            return false;
        }

        String[] parts = normalizedMove.split("\\s+");
        if (parts.length < 3 || parts.length > 4 || !isMoveCommand(parts[0])) {
            lastMessage = "Unknown command. Use: m from to or move from to";
            return false;
        }

        String from = parts[1];
        String to = parts[2];
        char promotionChoice = parts.length == 4 ? parts[3].charAt(0) : 'Q';

        int[] fromCoords = parseCoordinate(from);
        int[] toCoords = parseCoordinate(to);

        if (fromCoords == null || toCoords == null) {
            lastMessage = "Invalid coordinates. Use format like '7a' or 'a7'.";
            return false;
        }

        int fromRow = fromCoords[0];
        int fromCol = fromCoords[1];
        int toRow = toCoords[0];
        int toCol = toCoords[1];

        ChessPiece piece = board.getPiece(fromRow, fromCol);
        if (piece == null || piece.isEmpty()) {
            lastMessage = "No piece at position " + from;
            return false;
        }

        if (isWhiteTurn && piece.isBlack()) {
            lastMessage = "It's White's turn. Cannot move Black piece.";
            return false;
        }
        if (!isWhiteTurn && piece.isWhite()) {
            lastMessage = "It's Black's turn. Cannot move White piece.";
            return false;
        }

        ChessBoard.MoveResult result = board.movePiece(fromRow, fromCol, toRow, toCol, isWhiteTurn, promotionChoice);
        if (!result.success) {
            lastMessage = "Invalid move for " + piece.toChar() + " from " + from + " to " + to + ". "
                    + board.getLastError() + " " + piece.getMoveRule();
            return false;
        }

        String player = isWhiteTurn ? "White" : "Black";
        if (result.capturedKing || board.isKingCaptured(!isWhiteTurn)) {
            gameOver = true;
            winner = player;
            lastMessage = winner + " captures the King! Game over!";
            return true;
        }

        lastMessage = buildMoveMessage(player, piece, from, to, result);
        isWhiteTurn = !isWhiteTurn;
        return true;
    }

    private boolean isMoveCommand(String command) {
        return command != null && (command.equalsIgnoreCase("m") || command.equalsIgnoreCase("move"));
    }

    private String buildMoveMessage(String player, ChessPiece piece, String from, String to, ChessBoard.MoveResult result) {
        if (result.castling) {
            return player + (result.kingSideCastle ? " castles kingside." : " castles queenside.");
        }
        if (result.promotion) {
            return player + " moves " + piece.toChar() + " from " + from + " to " + to
                    + " and promotes to " + result.promotedPiece.toChar() + ".";
        }
        if (result.enPassant) {
            return player + " captures " + result.capturedPiece.toChar() + " en passant at " + to + ".";
        }
        if (!result.capturedPiece.isEmpty()) {
            return player + " captures " + result.capturedPiece.toChar() + " at " + to + ".";
        }
        return player + " moves " + piece.toChar() + " from " + from + " to " + to + ".";
    }

    private int[] parseCoordinate(String coord) {
        if (coord == null || coord.length() < 2 || coord.length() > 3) {
            return null;
        }

        coord = coord.trim().toLowerCase();
        int row;
        int col;

        try {
            if (Character.isDigit(coord.charAt(0))) {
                int rank = Integer.parseInt(coord.substring(0, coord.length() - 1));
                col = coord.charAt(coord.length() - 1) - 'a';
                row = 8 - rank;
            } else if (Character.isLetter(coord.charAt(0))) {
                col = coord.charAt(0) - 'a';
                int rank = Integer.parseInt(coord.substring(1));
                row = 8 - rank;
            } else {
                return null;
            }
        } catch (NumberFormatException e) {
            return null;
        }

        if (row < 0 || row >= 8 || col < 0 || col >= 8) {
            return null;
        }
        return new int[]{row, col};
    }

    @Override
    public boolean isGameOver() {
        return gameOver;
    }

    @Override
    public String getWinner() {
        return winner;
    }

    @Override
    public String getStatus() {
        if (gameOver) {
            return "Game Over - " + winner + " wins";
        }
        return (isWhiteTurn ? "White" : "Black") + "'s turn";
    }

    @Override
    public String getBoardString() {
        StringBuilder sb = new StringBuilder();
        sb.append("  a b c d e f g h\n");
        for (int row = 0; row < board.getSize(); row++) {
            sb.append(board.getSize() - row).append(' ');
            for (int col = 0; col < board.getSize(); col++) {
                sb.append(board.getPiece(row, col).toDisplay()).append(' ');
            }
            sb.append('\n');
        }
        sb.append("Legend: Black=uppercase (K,Q,R,B,N,P), White=lowercase (k,q,r,b,n,p), empty=.\n");
        return sb.toString();
    }

    @Override
    public String getLastMessage() {
        return lastMessage;
    }

    @Override
    public String getPlayerInfo() {
        return isWhiteTurn ? "White" : "Black";
    }

    @Override
    public void reset() {
        board.reset();
        isWhiteTurn = true;
        gameOver = false;
        winner = null;
        lastMessage = "White's turn";
    }

    public ChessBoard getBoard() {
        return board;
    }

    @Override
    public boolean hasValidMoves() {
        return !gameOver;
    }

    @Override
    public int getBoardCount() {
        return 1;
    }
}


