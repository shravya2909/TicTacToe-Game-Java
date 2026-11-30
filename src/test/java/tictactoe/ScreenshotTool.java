package tictactoe;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Random;
import javax.imageio.ImageIO;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;

/**
 * Developer tool that plays a few scripted games and saves PNG screenshots for
 * the README. It needs a display; on a server run it through {@code xvfb-run}
 * (see {@code make screenshots}).
 */
public final class ScreenshotTool {

    private ScreenshotTool() {
    }

    public static void main(String[] args) throws Exception {
        Path out = Path.of(args.length > 0 ? args[0] : "docs/screenshots");
        Files.createDirectories(out);
        SwingUtilities.invokeAndWait(Main::useConsistentLookAndFeel);

        // 1. A fresh board.
        GamePanel panel = new GamePanel(new Random(3), 0);
        JFrame frame = show(panel);
        save(panel, out.resolve("new-game.png"));

        // 2. A round in progress between two people.
        click(panel, 4, 0, 8, 2);
        save(panel, out.resolve("two-players.png"));

        // 3. X wins the top row and the line is highlighted.
        click(panel, 1, 3, 7);
        save(panel, out.resolve("win.png"));
        frame.dispose();

        // 4. Two perfect players always draw.
        GamePanel vsComputer = new GamePanel(new Random(3), 0);
        frame = show(vsComputer);
        SwingUtilities.invokeAndWait(() -> vsComputer.selectOpponent(3));
        // Selecting an opponent starts a new round, which O (the computer) opens.
        ComputerPlayer expert = new ComputerPlayer(ComputerPlayer.Difficulty.UNBEATABLE, new Random(5));
        while (!vsComputer.game().isOver()) {
            if (vsComputer.game().current() == Mark.X) {
                click(vsComputer, expert.chooseMove(vsComputer.game().board(), Mark.X));
            }
            Thread.sleep(60);
        }
        save(vsComputer, out.resolve("vs-computer-draw.png"));
        frame.dispose();
        System.out.println("Screenshots written to " + out.toAbsolutePath());
    }

    private static JFrame show(GamePanel panel) throws Exception {
        JFrame frame = new JFrame("Tic-Tac-Toe");
        SwingUtilities.invokeAndWait(() -> {
            frame.setContentPane(panel);
            frame.pack();
            frame.setVisible(true);
        });
        Thread.sleep(300);
        return frame;
    }

    private static void click(GamePanel panel, int... cells) throws Exception {
        for (int cell : cells) {
            SwingUtilities.invokeAndWait(() -> panel.tile(cell).doClick());
            Thread.sleep(80);
        }
    }

    private static void save(GamePanel panel, Path file) throws Exception {
        Thread.sleep(250);
        BufferedImage[] image = new BufferedImage[1];
        SwingUtilities.invokeAndWait(() -> {
            image[0] = new BufferedImage(panel.getWidth(), panel.getHeight(), BufferedImage.TYPE_INT_RGB);
            Graphics2D g = image[0].createGraphics();
            panel.paint(g);
            g.dispose();
        });
        ImageIO.write(image[0], "png", new File(file.toString()));
    }
}
