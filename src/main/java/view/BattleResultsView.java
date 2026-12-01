package view;

import interface_adapter.battle_results.BattleResultsViewModel;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.Image;
import java.awt.RenderingHints;
import java.util.List;

/**
 * Shown when a battle ends: the result, a few stats, and buttons to go on.
 * The final moment of the battle is drawn dimmed behind the panel.
 */
public class BattleResultsView extends JPanel {

    private static final Color PANEL = new Color(16, 36, 50, 235);
    private static final Color BORDER = new Color(96, 190, 220);
    private static final Color TEXT = new Color(232, 240, 245);
    private static final Color MUTED = new Color(160, 185, 200);
    private static final Color WIN = new Color(255, 214, 102);
    private static final Color LOSE = new Color(240, 110, 110);

    private final BattleResultsViewModel viewModel;
    private final Image backdrop;
    private final JButton nextWave;

    public BattleResultsView(BattleResultsViewModel viewModel, Image backdrop,
                             Runnable onNextWave, Runnable onPlayAgain, Runnable onQuit) {
        this.viewModel = viewModel;
        this.backdrop = backdrop;

        setLayout(new GridBagLayout());
        setBackground(new Color(10, 24, 34));
        setPreferredSize(new Dimension(1120, 672));

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 0));
        buttons.setOpaque(false);
        // Leaves room above the buttons for the text drawn in paintComponent.
        buttons.setBorder(BorderFactory.createEmptyBorder(250, 0, 0, 0));

        nextWave = button("Next Wave", onNextWave);
        buttons.add(nextWave);
        buttons.add(button("Play Again", onPlayAgain));
        buttons.add(button("Quit", onQuit));
        add(buttons);

        viewModel.addPropertyChangeListener(e -> refresh());
        refresh();
    }

    private JButton button(String label, Runnable action) {
        JButton button = new JButton(label);
        button.setFont(new Font("Dialog", Font.BOLD, 15));
        button.setForeground(TEXT);
        button.setBackground(new Color(30, 70, 92));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1),
                BorderFactory.createEmptyBorder(9, 22, 9, 22)));
        button.setContentAreaFilled(true);
        button.setOpaque(true);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.addActionListener(e -> {
            button.setText(label.equals("Quit") ? label : "Loading...");
            action.run();
        });
        return button;
    }

    private void refresh() {
        nextWave.setVisible(viewModel.isVictory());
        revalidate();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        if (backdrop != null) {
            g.drawImage(backdrop, 0, 0, getWidth(), getHeight(), null);
        }
        g.setColor(new Color(4, 10, 16, 165));
        g.fillRect(0, 0, getWidth(), getHeight());

        int w = 460;
        int h = 340;
        int x = (getWidth() - w) / 2;
        int y = (getHeight() - h) / 2;

        g.setColor(PANEL);
        g.fillRoundRect(x, y, w, h, 18, 18);
        g.setStroke(new BasicStroke(2f));
        g.setColor(BORDER);
        g.drawRoundRect(x, y, w, h, 18, 18);

        Color accent = viewModel.isVictory() ? WIN
                : viewModel.getTitle().equals("ESCAPED") ? BORDER : LOSE;
        g.setPaint(new GradientPaint(x, y, accent, x + w, y, accent.darker()));
        g.fillRoundRect(x + 30, y + 92, w - 60, 3, 3, 3);

        centered(g, viewModel.getTitle(), new Font("Dialog", Font.BOLD, 40), accent, y + 62);
        centered(g, viewModel.getSubtitle(), new Font("Dialog", Font.PLAIN, 16), MUTED, y + 122);

        List<String> stats = viewModel.getStats();
        Font statFont = new Font("Dialog", Font.BOLD, 16);
        for (int i = 0; i < stats.size(); i++) {
            centered(g, stats.get(i), statFont, TEXT, y + 166 + i * 28);
        }

        g.dispose();
    }

    private void centered(Graphics2D g, String text, Font font, Color color, int baseline) {
        g.setFont(font);
        FontMetrics metrics = g.getFontMetrics();
        g.setColor(color);
        g.drawString(text, (getWidth() - metrics.stringWidth(text)) / 2, baseline);
    }
}
