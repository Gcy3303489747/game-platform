package com.gameplatform.core;

public class GameException extends RuntimeException {
    public enum ErrorCode {
        INVALID_MOVE("Invalid move"),
        GAME_OVER("Game is already over"),
        OUT_OF_BOUNDS("Coordinate out of bounds"),
        INVALID_FORMAT("Invalid input format"),
        NO_VALID_MOVES("No valid moves available"),
        UNKNOWN_GAME("Unknown game mode"),
        INVALID_BOARD("Invalid board number");

        private final String message;

        ErrorCode(String message) {
            this.message = message;
        }

        public String getMessage() {
            return message;
        }
    }

    private final ErrorCode errorCode;

    public GameException(ErrorCode errorCode) {
        super(errorCode.getMessage());
        this.errorCode = errorCode;
    }

    public GameException(ErrorCode errorCode, String detail) {
        super(errorCode.getMessage() + ": " + detail);
        this.errorCode = errorCode;
    }

    public ErrorCode getErrorCode() {
        return errorCode;
    }
}

