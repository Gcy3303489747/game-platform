package com.gameplatform.core.board;

import java.io.Serializable;

public enum Piece implements Serializable {
    BLACK, WHITE, EMPTY;

    private static final long serialVersionUID = 1L;

    public Piece opposite() {
        return this == BLACK ? WHITE : (this == WHITE ? BLACK : EMPTY);
    }
}


