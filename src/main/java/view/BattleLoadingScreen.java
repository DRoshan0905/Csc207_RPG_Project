package view;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.event.MouseAdapter;

/** Shows the artwork and a progress message while battle assets load. */
final class BattleLoadingScreen extends BackdropPanel {
    private final JLabel message = new JLabel("", SwingConstants.CENTER);
    private final JProgressBar progress = new JProgressBar();

    BattleLoadingScreen() {
        super(new GridBagLayout(), 110);
        JPanel card = new JPanel(new BorderLayout(0, 14));
        card.setBackground(GameWindowStyle.PANEL);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(GameWindowStyle.BORDER),
                BorderFactory.createEmptyBorder(22, 32, 22, 32)));
        message.setForeground(GameWindowStyle.ACCENT);
        message.setFont(message.getFont().deriveFont(Font.BOLD, 22f));
        progress.setPreferredSize(new Dimension(240, 8));
        progress.setForeground(GameWindowStyle.ACCENT);
        progress.setBackground(GameWindowStyle.BACKGROUND);
        progress.setBorderPainted(false);
        card.add(message, BorderLayout.NORTH);
        card.add(progress, BorderLayout.CENTER);
        add(card);
        addMouseListener(new MouseAdapter() { });
    }

    void showMessage(String text) {
        message.setText(text);
        progress.setIndeterminate(true);
        setVisible(true);
    }

    void hideScreen() {
        progress.setIndeterminate(false);
        setVisible(false);
    }
}
