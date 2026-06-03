package com.gameplatform.games.minesweeper;

import com.gameplatform.core.GameInterface;
import com.gameplatform.core.board.GridBoard;
import com.gameplatform.core.board.CellState;

import java.io.Serializable;

public class MinesweeperGame implements GameInterface, Serializable {
    private static final long serialVersionUID = 1L;
    private GridBoard<CellState> board;
    private static final String MODE = "MINESWEEPER";
    private static final int SIZE = 8;
    private static final int MINE_COUNT = 10;
    private String lastMessage;
    private boolean minesGenerated;
    private boolean gameOver;
    private boolean gameWon;
    private int flagCount;

    public MinesweeperGame() {
        board = new GridBoard<>(SIZE, CellState::new);
        lastMessage = "Click a cell to start";
        minesGenerated = false;
        gameOver = false;
        gameWon = false;
        flagCount = 0;
    }

    private void generateMines(int excludeRow, int excludeCol) {
        int minesPlaced = 0;
        while (minesPlaced < MINE_COUNT) {
            int row = (int) (Math.random() * SIZE);
            int col = (int) (Math.random() * SIZE);
            CellState cell = board.getCell(row, col);
            if (!cell.isMine() && 
                (row != excludeRow || col != excludeCol) &&
                Math.abs(row - excludeRow) > 1 && Math.abs(col - excludeCol) > 1) {
                cell.setMine(true);
                minesPlaced++;
            }
        }
        minesGenerated = true;
        calculateAdjacentMines();
    }

    private void calculateAdjacentMines() {
        for (int i = 0; i < SIZE; i++) {
            for (int j = 0; j < SIZE; j++) {
                CellState cell = board.getCell(i, j);
                if (!cell.isMine()) {
                    int count = 0;
                    for (int di = -1; di <= 1; di++) {
                        for (int dj = -1; dj <= 1; dj++) {
                            if (di == 0 && dj == 0) continue;
                            int ni = i + di;
                            int nj = j + dj;
                            if (board.isValidPosition(ni, nj)) {
                                if (board.getCell(ni, nj).isMine()) {
                                    count++;
                                }
                            }
                        }
                    }
                    cell.setAdjacentMines(count);
                }
            }
        }
    }

    private void checkWin() {
        int revealedCount = 0;
        int totalSafeCells = SIZE * SIZE - MINE_COUNT;

        for (int i = 0; i < SIZE; i++) {
            for (int j = 0; j < SIZE; j++) {
                CellState cell = board.getCell(i, j);
                if (cell.isRevealed() && !cell.isMine()) {
                    revealedCount++;
                }
            }
        }

        if (revealedCount == totalSafeCells) {
            gameOver = true;
            gameWon = true;
        }
    }

    @Override
    public boolean makeMove(String move) {
        if (gameOver) {
            lastMessage = "Game is already over";
            return false;
        }

        String normalizedMove = move.trim();
        String command = normalizedMove.toUpperCase();

        if (command.startsWith("F ") || command.startsWith("FLAG ")) {
            String[] parts = normalizedMove.split("\\s+");
            if (parts.length != 2) {
                lastMessage = "Invalid flag format";
                return false;
            }
            String coord = parts[1];
            return processCoord(coord, true);
        }

        return processCoord(normalizedMove, false);
    }

    private boolean processCoord(String coord, boolean isFlag) {
        if (coord.length() < 2) {
            lastMessage = "Invalid coordinate";
            return false;
        }

        int row = -1;
        int col = -1;

        if (Character.isDigit(coord.charAt(0))) {
            try {
                int i = 0;
                while (i < coord.length() && Character.isDigit(coord.charAt(i))) {
                    i++;
                }
                row = Integer.parseInt(coord.substring(0, i)) - 1;
                col = Character.toUpperCase(coord.charAt(i)) - 'A';
            } catch (Exception e) {
                lastMessage = "Invalid coordinate format";
                return false;
            }
        } else {
            try {
                col = Character.toUpperCase(coord.charAt(0)) - 'A';
                row = Integer.parseInt(coord.substring(1)) - 1;
            } catch (Exception e) {
                lastMessage = "Invalid coordinate format";
                return false;
            }
        }

        if (!board.isValidPosition(row, col)) {
            lastMessage = "Coordinate out of bounds";
            return false;
        }

        CellState cell = board.getCell(row, col);

        if (isFlag) {
            if (cell.isRevealed()) {
                lastMessage = "Cannot flag a revealed cell";
                return false;
            }
            if (cell.isFlagged()) {
                cell.setFlagged(false);
                flagCount--;
                lastMessage = "Flag removed at " + coord;
            } else {
                cell.setFlagged(true);
                flagCount++;
                lastMessage = "Flag placed at " + coord;
            }
            return true;
        } else {
            if (cell.isRevealed() || cell.isFlagged()) {
                lastMessage = "Cannot reveal this cell";
                return false;
            }

            if (!minesGenerated) {
                generateMines(row, col);
            }

            cell.setRevealed(true);

            if (cell.isMine()) {
                gameOver = true;
                gameWon = false;
                lastMessage = "You hit a mine!";
                return true;
            }

            checkWin();
            lastMessage = "Revealed " + coord;
            return true;
        }
    }

    @Override
    public boolean isGameOver() {
        return gameOver;
    }

    @Override
    public String getWinner() {
        if (!isGameOver()) {
            return null;
        }
        return gameWon ? "You Win!" : "You hit a mine!";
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
        return !isGameOver();
    }

    @Override
    public String getStatus() {
        if (isGameOver()) {
            return gameWon ? "Game Over - Won" : "Game Over - Lost";
        }
        return "Playing";
    }

    @Override
    public String getBoardString() {
        StringBuilder sb = new StringBuilder();
        sb.append("  A B C D E F G H\n");
        for (int i = 0; i < SIZE; i++) {
            sb.append((i + 1) + " ");
            for (int j = 0; j < SIZE; j++) {
                CellState cell = board.getCell(i, j);
                if (cell.isRevealed()) {
                    if (cell.isMine()) {
                        sb.append("* ");
                    } else {
                        int count = cell.getAdjacentMines();
                        if (count == 0) {
                            sb.append(". ");
                        } else {
                            sb.append(count + " ");
                        }
                    }
                } else if (cell.isFlagged()) {
                    sb.append("F ");
                } else {
                    sb.append("# ");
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
        return "Player";
    }

    @Override
    public void reset() {
        board = new GridBoard<>(SIZE, CellState::new);
        lastMessage = "Click a cell to start";
        minesGenerated = false;
        gameOver = false;
        gameWon = false;
        flagCount = 0;
    }

    public int getMineCount() {
        return MINE_COUNT;
    }

    public int getFlagCount() {
        return flagCount;
    }

    public boolean isMinesGenerated() {
        return minesGenerated;
    }

    public CellState getCell(int row, int col) {
        return board.getCell(row, col);
    }

    public int getSize() {
        return SIZE;
    }
}


