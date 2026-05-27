package canteen;

import javax.swing.*;
import java.awt.*;

/**
 * CanteenSystem — application entry point.
 *
 * Responsibilities:
 *   1. Set up the JFrame (title, size, close operation).
 *   2. Wire together {@link CanteenController} and {@link CanteenUI}.
 *   3. Launch the UI on the Event Dispatch Thread.
 *
 * All business logic lives in CanteenController.
 * All Swing panel construction lives in CanteenUI.
 */
public class CanteenSystem extends JFrame {

    public CanteenSystem() {
        setupFrame();

        CanteenController controller = new CanteenController();
        CanteenUI         ui         = new CanteenUI(this, controller);

        setLayout(new BorderLayout());
        add(ui.buildRoot(), BorderLayout.CENTER);

        setVisible(true);
    }

    private void setupFrame() {
        setTitle("TIP Manila Canteen System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(440, 720);
        setMinimumSize(new Dimension(400, 620));
        setLocationRelativeTo(null);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {}
            new CanteenSystem();
        });
    }
}