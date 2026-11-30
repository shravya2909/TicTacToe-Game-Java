package tictactoe;

import java.util.Random;

/**
 * Dependency-free tests. Run with {@code make test}; the process exits with a
 * non-zero status if any check fails.
 */
public final class AllTests {

    private static int checks;
    private static int failures;

    private AllTests() {
    }

    public static void main(String[] args) {
        boardDetectsEveryWinningLine();
        boardDetectsDraw();
        boardIsImmutableAndRejectsIllegalMoves();
        gameKeepsScoreAndAlternatesStarter();
        gameIgnoresMovesAfterRoundEnds();
        mediumComputerWinsAndBlocks();
        unbeatableComputerNeverLosesWhenSecond();
        unbeatableComputerNeverLosesWhenFirst();
        unbeatableComputerTakesAWinOverABlock();

        System.out.println(checks + " checks, " + failures + " failed");
        if (failures > 0) {
            System.exit(1);
        }
    }

    // ----- board -----

    private static void boardDetectsEveryWinningLine() {
        int[][] lines = {
            {0, 1, 2}, {3, 4, 5}, {6, 7, 8},
            {0, 3, 6}, {1, 4, 7}, {2, 5, 8},
            {0, 4, 8}, {2, 4, 6}
        };
        for (int[] line : lines) {
            Board board = Board.empty();
            for (int cell : line) {
                board = board.play(cell, Mark.O);
            }
            check(board.winner() == Mark.O, "O wins on line " + java.util.Arrays.toString(line));
            check(java.util.Arrays.equals(board.winningLine(), line), "winning line is reported");
        }
        check(Board.empty().winner() == null, "empty board has no winner");
    }

    private static void boardDetectsDraw() {
        // X O X
        // X O O
        // O X X
        int[] xs = {0, 2, 3, 7, 8};
        int[] os = {1, 4, 5, 6};
        Board board = Board.empty();
        for (int cell : xs) {
            board = board.play(cell, Mark.X);
        }
        for (int cell : os) {
            board = board.play(cell, Mark.O);
        }
        check(board.isFull(), "board is full");
        check(board.winner() == null, "no winner on the drawn board");
        check(board.isOver(), "a full board is over");
    }

    private static void boardIsImmutableAndRejectsIllegalMoves() {
        Board before = Board.empty();
        Board after = before.play(4, Mark.X);
        check(before.isEmpty(4), "play() leaves the original board untouched");
        check(after.get(4) == Mark.X, "play() returns the board with the move");
        check(throwsIllegalArgument(() -> after.play(4, Mark.O)), "taking a used cell throws");
        check(throwsIllegalArgument(() -> after.play(9, Mark.O)), "cell 9 is out of range");
        check(throwsIllegalArgument(() -> after.play(-1, Mark.O)), "cell -1 is out of range");
    }

    // ----- game -----

    private static void gameKeepsScoreAndAlternatesStarter() {
        Game game = new Game();
        for (int cell : new int[] {0, 3, 1, 4, 2}) { // X takes the top row
            check(game.play(cell), "legal move accepted");
        }
        check(game.winner() == Mark.X, "X wins the first round");
        check(game.wins(Mark.X) == 1 && game.wins(Mark.O) == 0, "score is 1-0");

        game.newRound();
        check(game.current() == Mark.O, "O starts the second round");
        for (int cell : new int[] {0, 3, 1, 4, 2}) { // O takes the top row
            game.play(cell);
        }
        check(game.winner() == Mark.O, "O wins the second round");
        check(game.wins(Mark.X) == 1 && game.wins(Mark.O) == 1, "score is 1-1");

        game.resetScores();
        check(game.wins(Mark.X) == 0 && game.wins(Mark.O) == 0 && game.draws() == 0, "scores reset");
        check(game.current() == Mark.X && !game.isOver(), "reset starts a fresh round with X");
    }

    private static void gameIgnoresMovesAfterRoundEnds() {
        Game game = new Game();
        for (int cell : new int[] {0, 3, 1, 4, 2}) {
            game.play(cell);
        }
        check(!game.play(8), "no moves after the round is over");
        check(!new Game().play(12), "out-of-range cells are rejected");
        Game taken = new Game();
        taken.play(0);
        check(!taken.play(0), "taken cells are rejected");
    }

    // ----- computer player -----

    private static void mediumComputerWinsAndBlocks() {
        ComputerPlayer medium = new ComputerPlayer(ComputerPlayer.Difficulty.MEDIUM, new Random(1));
        // X X . / O O . / . . .  with O to move: O should win at 5
        Board canWin = Board.empty()
            .play(0, Mark.X).play(3, Mark.O).play(1, Mark.X).play(4, Mark.O);
        check(medium.chooseMove(canWin, Mark.O) == 5, "medium takes an immediate win");
        // X X . / . O . / . . .  with O to move: O must block at 2
        Board mustBlock = Board.empty().play(0, Mark.X).play(4, Mark.O).play(1, Mark.X);
        check(medium.chooseMove(mustBlock, Mark.O) == 2, "medium blocks an immediate loss");
    }

    private static void unbeatableComputerTakesAWinOverABlock() {
        ComputerPlayer hard = new ComputerPlayer(ComputerPlayer.Difficulty.UNBEATABLE, new Random(1));
        // O can win at 5; X threatens 2. Winning beats blocking.
        Board board = Board.empty()
            .play(0, Mark.X).play(3, Mark.O).play(1, Mark.X).play(4, Mark.O);
        check(hard.chooseMove(board, Mark.O) == 5, "unbeatable wins instead of blocking");
    }

    private static void unbeatableComputerNeverLosesWhenSecond() {
        ComputerPlayer hard = new ComputerPlayer(ComputerPlayer.Difficulty.UNBEATABLE, new Random(7));
        int games = explore(Board.empty(), Mark.X, Mark.O, hard);
        check(games > 0, "explored " + games + " games with the computer playing O");
    }

    private static void unbeatableComputerNeverLosesWhenFirst() {
        ComputerPlayer hard = new ComputerPlayer(ComputerPlayer.Difficulty.UNBEATABLE, new Random(7));
        int games = explore(Board.empty(), Mark.X, Mark.X, hard);
        check(games > 0, "explored " + games + " games with the computer playing X");
    }

    /**
     * Plays every possible sequence of human moves against the computer and
     * checks the human never wins. Returns the number of finished games.
     */
    private static int explore(Board board, Mark toMove, Mark computerMark, ComputerPlayer computer) {
        if (board.winner() == computerMark.opponent()) {
            check(false, "the computer lost:\n" + board);
            return 1;
        }
        if (board.isOver()) {
            return 1;
        }
        if (toMove == computerMark) {
            int cell = computer.chooseMove(board, computerMark);
            return explore(board.play(cell, computerMark), toMove.opponent(), computerMark, computer);
        }
        int games = 0;
        for (int cell : board.emptyCells()) {
            games += explore(board.play(cell, toMove), toMove.opponent(), computerMark, computer);
        }
        return games;
    }

    // ----- helpers -----

    private static boolean throwsIllegalArgument(Runnable action) {
        try {
            action.run();
            return false;
        } catch (IllegalArgumentException expected) {
            return true;
        }
    }

    private static void check(boolean condition, String description) {
        checks++;
        if (!condition) {
            failures++;
            System.out.println("FAIL: " + description);
        }
    }
}
