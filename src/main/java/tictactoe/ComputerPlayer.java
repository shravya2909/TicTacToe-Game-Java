package tictactoe;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * A computer opponent with three difficulty levels. The hardest level searches
 * the whole game tree (negamax with alpha-beta pruning), so it never loses.
 */
public final class ComputerPlayer {

    public enum Difficulty {
        EASY("Easy"),
        MEDIUM("Medium"),
        UNBEATABLE("Unbeatable");

        private final String label;

        Difficulty(String label) {
            this.label = label;
        }

        public String label() {
            return label;
        }
    }

    private static final int INFINITY = 1000;

    private final Difficulty difficulty;
    private final Random random;

    public ComputerPlayer(Difficulty difficulty) {
        this(difficulty, new Random());
    }

    public ComputerPlayer(Difficulty difficulty, Random random) {
        this.difficulty = difficulty;
        this.random = random;
    }

    /** Picks a cell for {@code me}, who must be the player to move on {@code board}. */
    public int chooseMove(Board board, Mark me) {
        List<Integer> open = board.emptyCells();
        if (open.isEmpty()) {
            throw new IllegalStateException("No moves left on the board");
        }
        switch (difficulty) {
            case EASY:
                return pick(open);
            case MEDIUM:
                Integer win = findWinningMove(board, me);
                if (win != null) {
                    return win;
                }
                Integer block = findWinningMove(board, me.opponent());
                return block != null ? block : pick(open);
            default:
                return bestMove(board, me);
        }
    }

    private int pick(List<Integer> moves) {
        return moves.get(random.nextInt(moves.size()));
    }

    /** A cell that wins the round immediately for {@code mark}, or {@code null}. */
    static Integer findWinningMove(Board board, Mark mark) {
        for (int cell : board.emptyCells()) {
            if (board.play(cell, mark).winner() == mark) {
                return cell;
            }
        }
        return null;
    }

    private int bestMove(Board board, Mark me) {
        int bestScore = -INFINITY;
        List<Integer> best = new ArrayList<>();
        for (int cell : board.emptyCells()) {
            int score = -negamax(board.play(cell, me), me.opponent(), 1, -INFINITY, INFINITY);
            if (score > bestScore) {
                bestScore = score;
                best.clear();
            }
            if (score == bestScore) {
                best.add(cell);
            }
        }
        return pick(best); // several equally good moves: vary the play a little
    }

    /**
     * Score of {@code board} from the point of view of {@code toMove}: positive
     * if they win, negative if they lose, 0 for a draw. Quicker wins and slower
     * losses score higher.
     */
    private static int negamax(Board board, Mark toMove, int depth, int alpha, int beta) {
        if (board.winner() != null) {
            return -(10 - depth); // the previous player just won
        }
        if (board.isFull()) {
            return 0;
        }
        int best = -INFINITY;
        for (int cell : board.emptyCells()) {
            int score = -negamax(board.play(cell, toMove), toMove.opponent(), depth + 1, -beta, -alpha);
            best = Math.max(best, score);
            alpha = Math.max(alpha, score);
            if (alpha >= beta) {
                break;
            }
        }
        return best;
    }
}
