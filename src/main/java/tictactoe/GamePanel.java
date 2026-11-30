package tictactoe;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.awt.GridLayout;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.Timer;

/** The Swing user interface: a board, a status line, a scoreboard and a few controls. */
public final class GamePanel extends JPanel {

    private static final String[] OPPONENTS = {
        "Two players",
        "Computer: Easy",
        "Computer: Medium",
        "Computer: Unbeatable"
    };
    private static final ComputerPlayer.Difficulty[] DIFFICULTIES = {
        null,
        ComputerPlayer.Difficulty.EASY,
        ComputerPlayer.Difficulty.MEDIUM,
        ComputerPlayer.Difficulty.UNBEATABLE
    };

    private static final Color BACKGROUND = new Color(255, 228, 236);
    private static final Color HEADER = new Color(236, 64, 122);
    private static final Color TILE = new Color(255, 182, 193);
    private static final Color TILE_WIN = new Color(165, 214, 167);
    private static final Color TILE_DRAW = new Color(255, 204, 128);
    private static final Color X_COLOR = new Color(173, 20, 87);
    private static final Color O_COLOR = new Color(81, 45, 168);

    private final Game game = new Game();
    private final Random random;
    private final int computerDelayMs;
    private final String fontFamily = pickFontFamily();

    private final JButton[] tiles = new JButton[Board.CELLS];
    private final JLabel status = new JLabel("", JLabel.CENTER);
    private final JLabel score = new JLabel("", JLabel.CENTER);
    private final JComboBox<String> opponentBox = new JComboBox<>(OPPONENTS);

    private ComputerPlayer computer; // null when two people are playing
    private Timer computerTimer;

    public GamePanel() {
        this(new Random(), 450);
    }

    GamePanel(Random random, int computerDelayMs) {
        this.random = random;
        this.computerDelayMs = computerDelayMs;
        setLayout(new BorderLayout());
        setBackground(BACKGROUND);
        add(buildHeader(), BorderLayout.NORTH);
        add(buildBoard(), BorderLayout.CENTER);
        add(buildFooter(), BorderLayout.SOUTH);
        refresh();
    }

    private JLabel buildHeader() {
        status.setOpaque(true);
        status.setBackground(HEADER);
        status.setForeground(Color.WHITE);
        status.setFont(new Font(fontFamily, Font.BOLD, 34));
        status.setPreferredSize(new Dimension(520, 70));
        return status;
    }

    private JPanel buildBoard() {
        JPanel grid = new JPanel(new GridLayout(Board.SIZE, Board.SIZE, 8, 8));
        grid.setBackground(BACKGROUND);
        grid.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        for (int i = 0; i < Board.CELLS; i++) {
            final int cell = i;
            JButton tile = new JButton();
            tile.setFont(new Font(fontFamily, Font.BOLD, 96));
            tile.setFocusable(false);
            tile.setOpaque(true);
            tile.setBorderPainted(false);
            tile.setBackground(TILE);
            tile.addActionListener(e -> onTileClicked(cell));
            tiles[i] = tile;
            grid.add(tile);
        }
        grid.setPreferredSize(new Dimension(520, 520));
        return grid;
    }

    private JPanel buildFooter() {
        score.setFont(new Font(fontFamily, Font.BOLD, 20));
        score.setForeground(new Color(74, 20, 60));

        opponentBox.setFocusable(false);
        opponentBox.addActionListener(e -> onOpponentChanged());

        JButton newRound = new JButton("New round");
        newRound.setFocusable(false);
        newRound.addActionListener(e -> startNewRound());

        JButton resetScores = new JButton("Reset scores");
        resetScores.setFocusable(false);
        resetScores.addActionListener(e -> {
            cancelComputerMove();
            game.resetScores();
            refresh();
        });

        JPanel controls = new JPanel();
        controls.setBackground(BACKGROUND);
        controls.add(opponentBox);
        controls.add(newRound);
        controls.add(resetScores);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(BACKGROUND);
        footer.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));
        footer.add(score, BorderLayout.NORTH);
        footer.add(controls, BorderLayout.CENTER);
        return footer;
    }

    // ----- events -----

    private void onTileClicked(int cell) {
        if (isComputersTurn()) {
            return;
        }
        if (game.play(cell)) {
            refresh();
            scheduleComputerMove();
        }
    }

    private void onOpponentChanged() {
        ComputerPlayer.Difficulty difficulty = DIFFICULTIES[opponentBox.getSelectedIndex()];
        computer = difficulty == null ? null : new ComputerPlayer(difficulty, random);
        startNewRound();
    }

    private void startNewRound() {
        cancelComputerMove();
        game.newRound();
        refresh();
        scheduleComputerMove(); // the computer opens every other round
    }

    private boolean isComputersTurn() {
        return computer != null && !game.isOver() && game.current() == Mark.O;
    }

    private void scheduleComputerMove() {
        if (!isComputersTurn()) {
            return;
        }
        computerTimer = new Timer(computerDelayMs, e -> {
            if (isComputersTurn()) {
                game.play(computer.chooseMove(game.board(), Mark.O));
                refresh();
            }
        });
        computerTimer.setRepeats(false);
        computerTimer.start();
    }

    private void cancelComputerMove() {
        if (computerTimer != null) {
            computerTimer.stop();
            computerTimer = null;
        }
    }

    // ----- drawing -----

    private void refresh() {
        Board board = game.board();
        int[] line = board.winningLine();
        for (int i = 0; i < Board.CELLS; i++) {
            Mark mark = board.get(i);
            JButton tile = tiles[i];
            tile.setText(mark == null ? "" : mark.name());
            tile.setForeground(mark == Mark.X ? X_COLOR : O_COLOR);
            tile.setBackground(TILE);
            if (line != null && contains(line, i)) {
                tile.setBackground(TILE_WIN);
            } else if (game.isDraw()) {
                tile.setBackground(TILE_DRAW);
            }
        }
        status.setText(statusText());
        score.setText(name(Mark.X) + " " + game.wins(Mark.X)
            + "    Draws " + game.draws()
            + "    " + name(Mark.O) + " " + game.wins(Mark.O));
    }

    private String statusText() {
        if (game.isDraw()) {
            return "It's a draw!";
        }
        if (game.winner() != null) {
            if (computer != null) {
                return game.winner() == Mark.X ? "You win!" : "Computer wins!";
            }
            return game.winner() + " wins!";
        }
        if (computer != null) {
            return game.current() == Mark.X ? "Your turn (X)" : "Computer is thinking...";
        }
        return game.current() + "'s turn";
    }

    private String name(Mark mark) {
        if (computer == null) {
            return mark.name();
        }
        return mark == Mark.X ? "You" : "Computer";
    }

    private static boolean contains(int[] values, int target) {
        for (int v : values) {
            if (v == target) {
                return true;
            }
        }
        return false;
    }

    private static String pickFontFamily() {
        Set<String> available = new HashSet<>(Arrays.asList(
            GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
        for (String family : new String[] {"Comic Sans MS", "Segoe UI", "Helvetica Neue"}) {
            if (available.contains(family)) {
                return family;
            }
        }
        return Font.SANS_SERIF;
    }

    // ----- hooks used by the screenshot tool -----

    JButton tile(int index) {
        return tiles[index];
    }

    void selectOpponent(int index) {
        opponentBox.setSelectedIndex(index);
    }

    Game game() {
        return game;
    }
}
