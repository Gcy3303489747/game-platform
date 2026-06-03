package com.gameplatform.games.chess;

import java.io.Serializable;

public class ChessBoard implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final int SIZE = 8;

    private ChessPiece[][] board;
    private boolean whiteKingMoved;
    private boolean blackKingMoved;
    private boolean whiteKingSideRookMoved;
    private boolean whiteQueenSideRookMoved;
    private boolean blackKingSideRookMoved;
    private boolean blackQueenSideRookMoved;
    private int enPassantPawnRow = -1;
    private int enPassantPawnCol = -1;
    private String lastError = "";

    public ChessBoard() {
        board = new ChessPiece[SIZE][SIZE];
        initializeBoard();
    }

    private void initializeBoard() {
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                board[row][col] = ChessPiece.EMPTY;
            }
        }

        board[0][0] = ChessPiece.ROOK_BLACK;
        board[0][1] = ChessPiece.KNIGHT_BLACK;
        board[0][2] = ChessPiece.BISHOP_BLACK;
        board[0][3] = ChessPiece.QUEEN_BLACK;
        board[0][4] = ChessPiece.KING_BLACK;
        board[0][5] = ChessPiece.BISHOP_BLACK;
        board[0][6] = ChessPiece.KNIGHT_BLACK;
        board[0][7] = ChessPiece.ROOK_BLACK;
        for (int col = 0; col < SIZE; col++) {
            board[1][col] = ChessPiece.PAWN_BLACK;
        }

        board[7][0] = ChessPiece.ROOK_WHITE;
        board[7][1] = ChessPiece.KNIGHT_WHITE;
        board[7][2] = ChessPiece.BISHOP_WHITE;
        board[7][3] = ChessPiece.QUEEN_WHITE;
        board[7][4] = ChessPiece.KING_WHITE;
        board[7][5] = ChessPiece.BISHOP_WHITE;
        board[7][6] = ChessPiece.KNIGHT_WHITE;
        board[7][7] = ChessPiece.ROOK_WHITE;
        for (int col = 0; col < SIZE; col++) {
            board[6][col] = ChessPiece.PAWN_WHITE;
        }

        whiteKingMoved = false;
        blackKingMoved = false;
        whiteKingSideRookMoved = false;
        whiteQueenSideRookMoved = false;
        blackKingSideRookMoved = false;
        blackQueenSideRookMoved = false;
        clearEnPassant();
        lastError = "";
    }

    public ChessPiece getPiece(int row, int col) {
        if (!isValidPosition(row, col)) {
            return null;
        }
        return board[row][col];
    }

    public MoveResult movePiece(int fromRow, int fromCol, int toRow, int toCol, boolean isWhiteTurn, char promotionChoice) {
        lastError = "";
        if (!isValidPosition(fromRow, fromCol) || !isValidPosition(toRow, toCol)) {
            return fail("Invalid coordinates.");
        }
        if (fromRow == toRow && fromCol == toCol) {
            return fail("Source and destination are the same.");
        }

        ChessPiece piece = board[fromRow][fromCol];
        if (piece.isEmpty()) {
            return fail("No piece at source square.");
        }
        if (isWhiteTurn != piece.isWhite()) {
            return fail("It is not this piece's turn.");
        }

        ChessPiece target = board[toRow][toCol];
        if (!target.isEmpty() && target.isWhite() == piece.isWhite()) {
            return fail("Cannot capture your own piece.");
        }

        if (piece.isKing() && fromRow == toRow && Math.abs(toCol - fromCol) == 2) {
            return castle(fromRow, fromCol, toCol, piece);
        }

        MoveResult result = validateRegularMove(fromRow, fromCol, toRow, toCol, piece, promotionChoice);
        if (!result.success) {
            return result;
        }

        executeRegularMove(fromRow, fromCol, toRow, toCol, piece, result);
        return result;
    }

    public boolean movePiece(int fromRow, int fromCol, int toRow, int toCol, boolean isWhiteTurn) {
        return movePiece(fromRow, fromCol, toRow, toCol, isWhiteTurn, 'Q').success;
    }

    public String getLastError() {
        return lastError;
    }

    private MoveResult validateRegularMove(int fromRow, int fromCol, int toRow, int toCol, ChessPiece piece, char promotionChoice) {
        MoveResult result = new MoveResult();
        result.success = false;
        result.movedPiece = piece;
        result.capturedPiece = board[toRow][toCol];

        boolean valid;
        switch (piece) {
            case PAWN_WHITE:
                valid = validatePawnMove(fromRow, fromCol, toRow, toCol, true, result);
                break;
            case PAWN_BLACK:
                valid = validatePawnMove(fromRow, fromCol, toRow, toCol, false, result);
                break;
            case ROOK_WHITE:
            case ROOK_BLACK:
                valid = isValidRookMove(fromRow, fromCol, toRow, toCol);
                break;
            case KNIGHT_WHITE:
            case KNIGHT_BLACK:
                valid = isValidKnightMove(fromRow, fromCol, toRow, toCol);
                break;
            case BISHOP_WHITE:
            case BISHOP_BLACK:
                valid = isValidBishopMove(fromRow, fromCol, toRow, toCol);
                break;
            case QUEEN_WHITE:
            case QUEEN_BLACK:
                valid = isValidRookMove(fromRow, fromCol, toRow, toCol)
                        || isValidBishopMove(fromRow, fromCol, toRow, toCol);
                break;
            case KING_WHITE:
            case KING_BLACK:
                valid = isValidKingMove(fromRow, fromCol, toRow, toCol);
                break;
            default:
                valid = false;
                break;
        }

        if (!valid) {
            return fail("Move does not match " + piece.toChar() + " movement rules.");
        }

        if ((piece == ChessPiece.PAWN_WHITE && toRow == 0) || (piece == ChessPiece.PAWN_BLACK && toRow == 7)) {
            ChessPiece promoted = getPromotionPiece(piece.isWhite(), promotionChoice);
            if (promoted == ChessPiece.EMPTY) {
                return fail("Invalid promotion piece. Use Q, R, B, or N. A pawn cannot promote to King.");
            }
            result.promotion = true;
            result.promotedPiece = promoted;
        }

        result.success = true;
        result.capturedKing = result.capturedPiece.isKing();
        return result;
    }

    private boolean validatePawnMove(int fromRow, int fromCol, int toRow, int toCol, boolean isWhite, MoveResult result) {
        int direction = isWhite ? -1 : 1;
        int startRow = isWhite ? 6 : 1;

        if (toCol == fromCol && toRow == fromRow + direction && board[toRow][toCol].isEmpty()) {
            return true;
        }

        if (fromRow == startRow && toCol == fromCol && toRow == fromRow + 2 * direction
                && board[fromRow + direction][fromCol].isEmpty() && board[toRow][toCol].isEmpty()) {
            result.doublePawnMove = true;
            return true;
        }

        if (Math.abs(toCol - fromCol) == 1 && toRow == fromRow + direction) {
            ChessPiece target = board[toRow][toCol];
            if (!target.isEmpty() && target.isWhite() != isWhite) {
                return true;
            }
            if (target.isEmpty() && enPassantPawnRow == fromRow && enPassantPawnCol == toCol) {
                ChessPiece captured = board[fromRow][toCol];
                if (!captured.isEmpty() && captured.isWhite() != isWhite && isPawn(captured)) {
                    result.enPassant = true;
                    result.capturedPiece = captured;
                    result.enPassantCaptureRow = fromRow;
                    result.enPassantCaptureCol = toCol;
                    return true;
                }
            }
        }

        return false;
    }

    private MoveResult castle(int row, int kingCol, int toCol, ChessPiece king) {
        boolean white = king.isWhite();
        boolean kingSide = toCol > kingCol;
        int rookCol = kingSide ? 7 : 0;
        int rookToCol = kingSide ? 5 : 3;

        if (!canCastle(row, kingCol, toCol, king, true)) {
            MoveResult result = new MoveResult();
            result.success = false;
            return result;
        }

        board[row][toCol] = king;
        board[row][kingCol] = ChessPiece.EMPTY;
        board[row][rookToCol] = board[row][rookCol];
        board[row][rookCol] = ChessPiece.EMPTY;
        markKingMoved(white);
        markRookMoved(white, rookCol);
        clearEnPassant();

        MoveResult result = new MoveResult();
        result.success = true;
        result.movedPiece = king;
        result.capturedPiece = ChessPiece.EMPTY;
        result.castling = true;
        result.kingSideCastle = kingSide;
        return result;
    }

    private void executeRegularMove(int fromRow, int fromCol, int toRow, int toCol, ChessPiece piece, MoveResult result) {
        rememberMovedOriginalPiece(fromRow, fromCol, piece);
        rememberCapturedOriginalRook(toRow, toCol, result.capturedPiece);

        board[toRow][toCol] = result.promotion ? result.promotedPiece : piece;
        board[fromRow][fromCol] = ChessPiece.EMPTY;
        if (result.enPassant) {
            board[result.enPassantCaptureRow][result.enPassantCaptureCol] = ChessPiece.EMPTY;
        }

        clearEnPassant();
        if (result.doublePawnMove) {
            enPassantPawnRow = toRow;
            enPassantPawnCol = toCol;
        }
    }

    private MoveResult fail(String error) {
        lastError = error;
        MoveResult result = new MoveResult();
        result.success = false;
        return result;
    }

    private boolean isValidPosition(int row, int col) {
        return row >= 0 && row < SIZE && col >= 0 && col < SIZE;
    }

    public boolean isValidMove(int fromRow, int fromCol, int toRow, int toCol) {
        if (!isValidPosition(fromRow, fromCol) || !isValidPosition(toRow, toCol)) {
            return false;
        }
        ChessPiece piece = board[fromRow][fromCol];
        if (piece.isEmpty()) {
            return false;
        }
        ChessPiece target = board[toRow][toCol];
        if (!target.isEmpty() && target.isWhite() == piece.isWhite()) {
            return false;
        }
        if (piece.isKing() && fromRow == toRow && Math.abs(toCol - fromCol) == 2) {
            return canCastle(fromRow, fromCol, toCol, piece, false);
        }
        return validateRegularMove(fromRow, fromCol, toRow, toCol, piece, 'Q').success;
    }

    private boolean canCastle(int row, int kingCol, int toCol, ChessPiece king, boolean setError) {
        boolean white = king.isWhite();
        boolean kingSide = toCol > kingCol;
        int rookCol = kingSide ? 7 : 0;
        int step = kingSide ? 1 : -1;
        ChessPiece expectedRook = white ? ChessPiece.ROOK_WHITE : ChessPiece.ROOK_BLACK;

        if ((white && whiteKingMoved) || (!white && blackKingMoved)) {
            return castleError("Castling is not allowed after the king has moved.", setError);
        }
        if (kingSide && ((white && whiteKingSideRookMoved) || (!white && blackKingSideRookMoved))) {
            return castleError("Castling is not allowed after the rook has moved.", setError);
        }
        if (!kingSide && ((white && whiteQueenSideRookMoved) || (!white && blackQueenSideRookMoved))) {
            return castleError("Castling is not allowed after the rook has moved.", setError);
        }
        if (board[row][rookCol] != expectedRook) {
            return castleError("Castling rook is missing.", setError);
        }
        for (int col = kingCol + step; col != rookCol; col += step) {
            if (!board[row][col].isEmpty()) {
                return castleError("Castling path is blocked.", setError);
            }
        }
        if (isSquareAttacked(row, kingCol, !white)
                || isSquareAttacked(row, kingCol + step, !white)
                || isSquareAttacked(row, toCol, !white)) {
            return castleError("Castling through check is not allowed.", setError);
        }
        return true;
    }

    private boolean castleError(String error, boolean setError) {
        if (setError) {
            lastError = error;
        }
        return false;
    }

    private boolean isValidRookMove(int fromRow, int fromCol, int toRow, int toCol) {
        if (fromRow != toRow && fromCol != toCol) {
            return false;
        }
        return isPathClear(fromRow, fromCol, toRow, toCol);
    }

    private boolean isValidKnightMove(int fromRow, int fromCol, int toRow, int toCol) {
        int rowDiff = Math.abs(toRow - fromRow);
        int colDiff = Math.abs(toCol - fromCol);
        return (rowDiff == 2 && colDiff == 1) || (rowDiff == 1 && colDiff == 2);
    }

    private boolean isValidBishopMove(int fromRow, int fromCol, int toRow, int toCol) {
        if (Math.abs(toRow - fromRow) != Math.abs(toCol - fromCol)) {
            return false;
        }
        return isPathClear(fromRow, fromCol, toRow, toCol);
    }

    private boolean isValidKingMove(int fromRow, int fromCol, int toRow, int toCol) {
        int rowDiff = Math.abs(toRow - fromRow);
        int colDiff = Math.abs(toCol - fromCol);
        return rowDiff <= 1 && colDiff <= 1;
    }

    private boolean isPathClear(int fromRow, int fromCol, int toRow, int toCol) {
        int rowStep = Integer.compare(toRow, fromRow);
        int colStep = Integer.compare(toCol, fromCol);
        int row = fromRow + rowStep;
        int col = fromCol + colStep;

        while (row != toRow || col != toCol) {
            if (!board[row][col].isEmpty()) {
                return false;
            }
            row += rowStep;
            col += colStep;
        }
        return true;
    }

    private boolean isSquareAttacked(int row, int col, boolean byWhite) {
        for (int fromRow = 0; fromRow < SIZE; fromRow++) {
            for (int fromCol = 0; fromCol < SIZE; fromCol++) {
                ChessPiece attacker = board[fromRow][fromCol];
                if (attacker.isEmpty() || attacker.isWhite() != byWhite) {
                    continue;
                }
                if (attacksSquare(attacker, fromRow, fromCol, row, col)) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean attacksSquare(ChessPiece piece, int fromRow, int fromCol, int toRow, int toCol) {
        int rowDiff = Math.abs(toRow - fromRow);
        int colDiff = Math.abs(toCol - fromCol);

        switch (piece) {
            case PAWN_WHITE:
                return toRow == fromRow - 1 && colDiff == 1;
            case PAWN_BLACK:
                return toRow == fromRow + 1 && colDiff == 1;
            case ROOK_WHITE:
            case ROOK_BLACK:
                return (fromRow == toRow || fromCol == toCol) && isPathClear(fromRow, fromCol, toRow, toCol);
            case KNIGHT_WHITE:
            case KNIGHT_BLACK:
                return isValidKnightMove(fromRow, fromCol, toRow, toCol);
            case BISHOP_WHITE:
            case BISHOP_BLACK:
                return rowDiff == colDiff && isPathClear(fromRow, fromCol, toRow, toCol);
            case QUEEN_WHITE:
            case QUEEN_BLACK:
                return ((fromRow == toRow || fromCol == toCol) || rowDiff == colDiff)
                        && isPathClear(fromRow, fromCol, toRow, toCol);
            case KING_WHITE:
            case KING_BLACK:
                return rowDiff <= 1 && colDiff <= 1;
            default:
                return false;
        }
    }

    private boolean isPawn(ChessPiece piece) {
        return piece == ChessPiece.PAWN_WHITE || piece == ChessPiece.PAWN_BLACK;
    }

    private ChessPiece getPromotionPiece(boolean white, char promotionChoice) {
        switch (Character.toUpperCase(promotionChoice)) {
            case 'Q':
                return white ? ChessPiece.QUEEN_WHITE : ChessPiece.QUEEN_BLACK;
            case 'R':
                return white ? ChessPiece.ROOK_WHITE : ChessPiece.ROOK_BLACK;
            case 'B':
                return white ? ChessPiece.BISHOP_WHITE : ChessPiece.BISHOP_BLACK;
            case 'N':
                return white ? ChessPiece.KNIGHT_WHITE : ChessPiece.KNIGHT_BLACK;
            default:
                return ChessPiece.EMPTY;
        }
    }

    private void clearEnPassant() {
        enPassantPawnRow = -1;
        enPassantPawnCol = -1;
    }

    private void rememberMovedOriginalPiece(int fromRow, int fromCol, ChessPiece piece) {
        if (piece == ChessPiece.KING_WHITE) {
            markKingMoved(true);
        } else if (piece == ChessPiece.KING_BLACK) {
            markKingMoved(false);
        } else if (piece == ChessPiece.ROOK_WHITE && fromRow == 7) {
            markRookMoved(true, fromCol);
        } else if (piece == ChessPiece.ROOK_BLACK && fromRow == 0) {
            markRookMoved(false, fromCol);
        }
    }

    private void rememberCapturedOriginalRook(int row, int col, ChessPiece capturedPiece) {
        if (capturedPiece == ChessPiece.ROOK_WHITE && row == 7) {
            markRookMoved(true, col);
        } else if (capturedPiece == ChessPiece.ROOK_BLACK && row == 0) {
            markRookMoved(false, col);
        }
    }

    private void markKingMoved(boolean white) {
        if (white) {
            whiteKingMoved = true;
        } else {
            blackKingMoved = true;
        }
    }

    private void markRookMoved(boolean white, int rookCol) {
        if (white) {
            if (rookCol == 0) {
                whiteQueenSideRookMoved = true;
            } else if (rookCol == 7) {
                whiteKingSideRookMoved = true;
            }
        } else {
            if (rookCol == 0) {
                blackQueenSideRookMoved = true;
            } else if (rookCol == 7) {
                blackKingSideRookMoved = true;
            }
        }
    }

    public boolean isKingCaptured(boolean isWhite) {
        ChessPiece king = isWhite ? ChessPiece.KING_WHITE : ChessPiece.KING_BLACK;
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                if (board[row][col] == king) {
                    return false;
                }
            }
        }
        return true;
    }

    public int getSize() {
        return SIZE;
    }

    public void reset() {
        initializeBoard();
    }

    public static class MoveResult implements Serializable {
        private static final long serialVersionUID = 1L;
        public boolean success;
        public ChessPiece movedPiece = ChessPiece.EMPTY;
        public ChessPiece capturedPiece = ChessPiece.EMPTY;
        public boolean capturedKing;
        public boolean promotion;
        public ChessPiece promotedPiece = ChessPiece.EMPTY;
        public boolean enPassant;
        public int enPassantCaptureRow = -1;
        public int enPassantCaptureCol = -1;
        public boolean doublePawnMove;
        public boolean castling;
        public boolean kingSideCastle;
    }
}


