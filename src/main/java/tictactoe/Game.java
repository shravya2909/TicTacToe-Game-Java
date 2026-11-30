package tictactoe;

/**
 * Game state for a series of rounds: whose turn it is, the current board and
 * the running score. It knows nothing about the user interface.
 */
public final class Game {

    private Board board = Board.empty();
    private Mark current = Mark.X;
    private Mark starter = Mark.X;
    private int xWins;
    private int oWins;
    private int draws;

    public Board board() {
        return board;
    }

    /** The player to move, or the player who made the last move if the round is over. */
    public Mark current() {
        return current;
    }

    public boolean isOver() {
        return board.isOver();
    }

    /** The winner of the current round, or {@code null} if none (yet). */
    public Mark winner() {
        return board.winner();
    }

    public boolean isDraw() {
        return board.isFull() && board.winner() == null;
    }

    /**
     * Plays the current player's mark in {@code cell}.
     *
     * @return {@code false} if the move was not allowed (round over, bad or taken cell)
     */
    public boolean play(int cell) {
        if (isOver() || cell < 0 || cell >= Board.CELLS || !board.isEmpty(cell)) {
            return false;
        }
        board = board.play(cell, current);
        if (board.isOver()) {
            recordResult();
        } else {
            current = current.opponent();
        }
        return true;
    }

    private void recordResult() {
        Mark winner = board.winner();
        if (winner == Mark.X) {
            xWins++;
        } else if (winner == Mark.O) {
            oWins++;
        } else {
            draws++;
        }
    }

    /** Starts a fresh board. The player who starts alternates every round. */
    public void newRound() {
        starter = starter.opponent();
        board = Board.empty();
        current = starter;
    }

    /** Clears the score and starts over with X. */
    public void resetScores() {
        xWins = 0;
        oWins = 0;
        draws = 0;
        starter = Mark.X;
        current = Mark.X;
        board = Board.empty();
    }

    public int wins(Mark mark) {
        return mark == Mark.X ? xWins : oWins;
    }

    public int draws() {
        return draws;
    }
}
