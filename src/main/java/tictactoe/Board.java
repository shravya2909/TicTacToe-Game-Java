package tictactoe;

import java.util.ArrayList;
import java.util.List;

/**
 * An immutable 3x3 Tic-Tac-Toe board. Cells are numbered 0-8, left to right,
 * top to bottom. Playing a move returns a new board, which keeps the game
 * logic easy to test and lets the computer player search ahead safely.
 */
public final class Board {

    public static final int SIZE = 3;
    public static final int CELLS = SIZE * SIZE;

    private static final int[][] LINES = {
        {0, 1, 2}, {3, 4, 5}, {6, 7, 8}, // rows
        {0, 3, 6}, {1, 4, 7}, {2, 5, 8}, // columns
        {0, 4, 8}, {2, 4, 6}             // diagonals
    };

    private final Mark[] cells;

    private Board(Mark[] cells) {
        this.cells = cells;
    }

    public static Board empty() {
        return new Board(new Mark[CELLS]);
    }

    /** The mark in the given cell, or {@code null} if it is empty. */
    public Mark get(int index) {
        return cells[index];
    }

    public boolean isEmpty(int index) {
        return cells[index] == null;
    }

    /** Returns a new board with {@code mark} placed in {@code index}. */
    public Board play(int index, Mark mark) {
        if (index < 0 || index >= CELLS) {
            throw new IllegalArgumentException("Cell out of range: " + index);
        }
        if (cells[index] != null) {
            throw new IllegalArgumentException("Cell already taken: " + index);
        }
        Mark[] next = cells.clone();
        next[index] = mark;
        return new Board(next);
    }

    /** The three cells of the winning line, or {@code null} if nobody has won. */
    public int[] winningLine() {
        for (int[] line : LINES) {
            Mark m = cells[line[0]];
            if (m != null && m == cells[line[1]] && m == cells[line[2]]) {
                return line.clone();
            }
        }
        return null;
    }

    /** The winning mark, or {@code null} if nobody has won (yet). */
    public Mark winner() {
        int[] line = winningLine();
        return line == null ? null : cells[line[0]];
    }

    public boolean isFull() {
        for (Mark m : cells) {
            if (m == null) {
                return false;
            }
        }
        return true;
    }

    public boolean isOver() {
        return winningLine() != null || isFull();
    }

    public List<Integer> emptyCells() {
        List<Integer> open = new ArrayList<>();
        for (int i = 0; i < CELLS; i++) {
            if (cells[i] == null) {
                open.add(i);
            }
        }
        return open;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < CELLS; i++) {
            sb.append(cells[i] == null ? '.' : cells[i].name().charAt(0));
            if (i % SIZE == SIZE - 1 && i < CELLS - 1) {
                sb.append('\n');
            }
        }
        return sb.toString();
    }
}
