package com.gameplatform.games.chess;

import java.io.Serializable;

public enum ChessPiece implements Serializable {
    EMPTY,
    KING_WHITE, QUEEN_WHITE, ROOK_WHITE, BISHOP_WHITE, KNIGHT_WHITE, PAWN_WHITE,
    KING_BLACK, QUEEN_BLACK, ROOK_BLACK, BISHOP_BLACK, KNIGHT_BLACK, PAWN_BLACK;

    private static final long serialVersionUID = 1L;

    public boolean isWhite() {
        return this == KING_WHITE || this == QUEEN_WHITE || this == ROOK_WHITE ||
               this == BISHOP_WHITE || this == KNIGHT_WHITE || this == PAWN_WHITE;
    }

    public boolean isBlack() {
        return this == KING_BLACK || this == QUEEN_BLACK || this == ROOK_BLACK ||
               this == BISHOP_BLACK || this == KNIGHT_BLACK || this == PAWN_BLACK;
    }

    public boolean isKing() {
        return this == KING_WHITE || this == KING_BLACK;
    }

    public boolean isEmpty() {
        return this == EMPTY;
    }

    public String getMoveRule() {
        switch (this) {
            case PAWN_WHITE:
                return "White pawn: moves one square toward rank 8, two from rank 2, captures one square diagonally.";
            case PAWN_BLACK:
                return "Black pawn: moves one square toward rank 1, two from rank 7, captures one square diagonally.";
            case ROOK_WHITE:
            case ROOK_BLACK:
                return "Rook: moves any number of clear squares horizontally or vertically.";
            case KNIGHT_WHITE:
            case KNIGHT_BLACK:
                return "Knight: moves in an L shape, two squares one way and one square perpendicular.";
            case BISHOP_WHITE:
            case BISHOP_BLACK:
                return "Bishop: moves any number of clear squares diagonally.";
            case QUEEN_WHITE:
            case QUEEN_BLACK:
                return "Queen: moves any number of clear squares horizontally, vertically, or diagonally.";
            case KING_WHITE:
            case KING_BLACK:
                return "King: moves one square in any direction.";
            default:
                return "Empty square.";
        }
    }

    public String toDisplay() {
        switch (this) {
            case KING_WHITE: return "k";
            case QUEEN_WHITE: return "q";
            case ROOK_WHITE: return "r";
            case BISHOP_WHITE: return "b";
            case KNIGHT_WHITE: return "n";
            case PAWN_WHITE: return "p";
            case KING_BLACK: return "K";
            case QUEEN_BLACK: return "Q";
            case ROOK_BLACK: return "R";
            case BISHOP_BLACK: return "B";
            case KNIGHT_BLACK: return "N";
            case PAWN_BLACK: return "P";
            default: return ".";
        }
    }

    public char toChar() {
        switch (this) {
            case KING_WHITE: return 'k';
            case QUEEN_WHITE: return 'q';
            case ROOK_WHITE: return 'r';
            case BISHOP_WHITE: return 'b';
            case KNIGHT_WHITE: return 'n';
            case PAWN_WHITE: return 'p';
            case KING_BLACK: return 'K';
            case QUEEN_BLACK: return 'Q';
            case ROOK_BLACK: return 'R';
            case BISHOP_BLACK: return 'B';
            case KNIGHT_BLACK: return 'N';
            case PAWN_BLACK: return 'P';
            default: return '.';
        }
    }

    public static ChessPiece fromChar(char c) {
        switch (c) {
            case 'K': return KING_WHITE;
            case 'Q': return QUEEN_WHITE;
            case 'R': return ROOK_WHITE;
            case 'B': return BISHOP_WHITE;
            case 'N': return KNIGHT_WHITE;
            case 'P': return PAWN_WHITE;
            case 'k': return KING_BLACK;
            case 'q': return QUEEN_BLACK;
            case 'r': return ROOK_BLACK;
            case 'b': return BISHOP_BLACK;
            case 'n': return KNIGHT_BLACK;
            case 'p': return PAWN_BLACK;
            default: return EMPTY;
        }
    }
}


