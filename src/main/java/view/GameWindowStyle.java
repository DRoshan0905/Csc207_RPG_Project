package view;

import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.KeyStroke;
import javax.swing.ScrollPaneConstants;
import javax.swing.WindowConstants;
import javax.swing.border.Border;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.plaf.metal.MetalButtonUI;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.GridLayout;
import java.awt.Rectangle;
import java.awt.event.KeyEvent;

/** Shared colors, buttons, scroll bars and dialog styling for the game's Swing screens. */
final class GameWindowStyle {
    static final Color BACKGROUND = new Color(10, 24, 34);
    static final Color PANEL = new Color(13, 36, 51);
    static final Color TEXT = new Color(239, 248, 255);
    static final Color MUTED = new Color(166, 194, 209);
    static final Color ACCENT = new Color(105, 217, 242);
    static final Color BORDER = new Color(53, 92, 113);
    private static final Color DISABLED_TEXT = new Color(120, 149, 164);

    private GameWindowStyle() {
    }

    static JButton button(String label, boolean primary) {
        JButton button = new JButton(label);
        button.setUI(new MetalButtonUI() {
            @Override
            protected Color getDisabledTextColor() {
                return DISABLED_TEXT;
            }

            @Override
            protected void paintFocus(Graphics graphics, AbstractButton target,
                                      Rectangle view, Rectangle text, Rectangle icon) {
                graphics.setColor(ACCENT);
                graphics.fillRect(3, target.getHeight() - 4, target.getWidth() - 6, 2);
            }

            @Override
            protected Color getSelectColor() {
                return BACKGROUND;
            }
        });
        button.setRolloverEnabled(true);
        button.setForeground(primary ? ACCENT : TEXT);
        button.setBackground(PANEL);
        Border padding = BorderFactory.createEmptyBorder(7, 14, 7, 14);
        Border standardBorder = BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDER), padding);
        button.setBorder(standardBorder);
        if (primary) {
            Border accentBorder = BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(ACCENT), padding);
            button.setBorder(accentBorder);
            button.addPropertyChangeListener("enabled", event ->
                    button.setBorder(button.isEnabled() ? accentBorder : standardBorder));
        }
        button.getModel().addChangeListener(event -> button.setBackground(
                button.isEnabled() && button.getModel().isRollover() ? BORDER : PANEL));
        return button;
    }

    static JTextArea textArea(String text, int rows, int columns) {
        JTextArea area = new JTextArea(text, rows, columns);
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setOpaque(false);
        area.setForeground(TEXT);
        area.setCaretColor(ACCENT);
        area.setSelectionColor(BORDER);
        area.setSelectedTextColor(TEXT);
        area.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        return area;
    }

    static JScrollPane scrollPane(JTextArea area) {
        JScrollPane scroll = new JScrollPane(area, ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setBorder(BorderFactory.createLineBorder(BORDER));
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        JScrollBar bar = scroll.getVerticalScrollBar();
        bar.setBackground(BACKGROUND);
        bar.setUI(new BasicScrollBarUI() {
            @Override
            protected void configureScrollBarColors() {
                trackColor = BACKGROUND;
                thumbColor = BORDER;
                thumbDarkShadowColor = BORDER;
                thumbHighlightColor = BORDER;
                thumbLightShadowColor = BORDER;
            }

            @Override
            protected JButton createDecreaseButton(int orientation) {
                return hiddenArrow();
            }

            @Override
            protected JButton createIncreaseButton(int orientation) {
                return hiddenArrow();
            }

            private JButton hiddenArrow() {
                JButton arrow = new JButton();
                arrow.setPreferredSize(new Dimension(0, 0));
                return arrow;
            }
        });
        return scroll;
    }

    static int showDialog(JFrame owner, String title, String subtitle, JComponent body, String... choices) {
        JDialog dialog = new JDialog(owner, title, true);
        dialog.setUndecorated(true);
        dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

        boolean translucent = dialog.getGraphicsConfiguration().isTranslucencyCapable();
        if (translucent) {
            dialog.setBackground(new Color(0, 0, 0, 0));
        }
        JPanel panel = dialogSurface(translucent, choices.length > 1);
        JPanel header = new JPanel(new GridLayout(0, 1, 0, 4));
        header.setOpaque(false);
        JLabel heading = new JLabel(title);
        heading.setForeground(ACCENT);
        heading.setFont(heading.getFont().deriveFont(Font.BOLD, 18f));
        header.add(heading);
        if (subtitle != null) {
            JLabel detail = new JLabel(subtitle);
            detail.setForeground(MUTED);
            header.add(detail);
        }
        panel.add(header, BorderLayout.NORTH);
        panel.add(body, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        int[] result = {-1};
        for (int index = 0; index < choices.length; index++) {
            int choice = index;
            JButton action = button(choices[index], index == 0);
            action.addActionListener(event -> {
                result[0] = choice;
                dialog.dispose();
            });
            actions.add(action);
            if (index == 0) {
                dialog.getRootPane().setDefaultButton(action);
            }
        }
        panel.add(actions, BorderLayout.SOUTH);
        panel.registerKeyboardAction(event -> dialog.dispose(), KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
        dialog.setContentPane(panel);
        dialog.pack();
        dialog.setLocationRelativeTo(owner);
        dialog.setVisible(true);
        return result[0];
    }

    static JPanel dialogSurface(boolean translucent, boolean confirmation) {
        Color base = confirmation ? BACKGROUND : PANEL;
        int alpha = translucent ? (confirmation ? 242 : 215) : 255;
        Color fill = new Color(base.getRed(), base.getGreen(), base.getBlue(), alpha);
        JPanel panel = new JPanel(new BorderLayout(0, 12)) {
            @Override
            protected void paintComponent(Graphics graphics) {
                super.paintComponent(graphics);
                graphics.setColor(fill);
                graphics.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(confirmation ? ACCENT : BORDER),
                BorderFactory.createEmptyBorder(16, 18, 16, 18)));
        return panel;
    }
}
