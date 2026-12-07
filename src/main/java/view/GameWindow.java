package view;

import interface_adapter.BattleLogController;
import interface_adapter.BattleLogViewData;
import interface_adapter.LoadGameController;
import interface_adapter.SaveGameController;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import javax.swing.WindowConstants;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;
import java.util.concurrent.ExecutionException;

/** The main window: title menu, team builder, battle screen and save dialogs. */
public final class GameWindow extends JFrame {
    private final LoadGameController loader;
    private final BattleLoadingScreen loadingScreen = new BattleLoadingScreen();
    private final JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
    private final JLabel status = new JLabel("Save to keep your progress.");
    private final JButton save = GameWindowStyle.button("Save", true);
    private final JButton saveAndExit = GameWindowStyle.button("Save & Exit", false);
    private final JButton battleLog = GameWindowStyle.button("Battle Log", false);
    private final JButton newGame = GameWindowStyle.button("New Game", false);
    private final JButton continueGame = GameWindowStyle.button("Continue", true);
    private final JButton savedLog = GameWindowStyle.button("View Saved Log", false);
    private SaveGameController saver;
    private BattleLogController logs;
    private BattleView view;
    private boolean busy;
    private boolean ownsSave;

    public GameWindow(LoadGameController loader) {
        super("RPG Battle");
        this.loader = loader;
        setGlassPane(loadingScreen);
        setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent event) {
                requestExit();
            }
        });
        toolbar.setBackground(GameWindowStyle.BACKGROUND);
        toolbar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, GameWindowStyle.BORDER));
        toolbar.add(save);
        toolbar.add(saveAndExit);
        toolbar.add(battleLog);
        status.setForeground(GameWindowStyle.MUTED);
        status.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        save.addActionListener(event -> requestSave(false));
        saveAndExit.addActionListener(event -> requestSave(true));
        battleLog.addActionListener(event -> showBattleLog());
        savedLog.addActionListener(event -> showSavedLog());
    }

    public void showTitleMenu(Runnable onNewGame, Runnable onContinue) {
        newGame.addActionListener(event -> onNewGame.run());
        continueGame.addActionListener(event -> onContinue.run());
        JPanel menu = new BackdropPanel(new GridBagLayout(), 70);
        menu.setPreferredSize(new Dimension(1080, 640));
        JPanel choices = new JPanel(new GridLayout(0, 1, 0, 12));
        choices.setBackground(GameWindowStyle.PANEL);
        choices.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(GameWindowStyle.BORDER),
                BorderFactory.createEmptyBorder(24, 32, 28, 32)));
        JLabel title = new JLabel("RPG Battle", SwingConstants.CENTER);
        title.setForeground(GameWindowStyle.ACCENT);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 28f));
        choices.add(title);
        choices.add(newGame);
        choices.add(continueGame);
        choices.add(savedLog);
        menu.add(choices);
        JPanel screen = new JPanel(new BorderLayout());
        screen.setBackground(GameWindowStyle.BACKGROUND);
        screen.add(menu, BorderLayout.CENTER);
        screen.add(status, BorderLayout.SOUTH);
        setContentPane(screen);
        setBusy(false, "Choose New Game or Continue.");
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    public void bindBattle(BattleView battleView, SaveGameController saver,
                           BattleLogController logs, boolean restored) {
        view = battleView;
        this.saver = saver;
        this.logs = logs;
        if (restored) {
            ownsSave = true;
            view.markSaved();
        }
    }

    public void startNewRun() {
        ownsSave = false;
    }

    public JPanel withSaveControls(JComponent center) {
        JPanel screen = new JPanel(new BorderLayout());
        screen.setBackground(GameWindowStyle.BACKGROUND);
        screen.add(toolbar, BorderLayout.NORTH);
        screen.add(center, BorderLayout.CENTER);
        screen.add(status, BorderLayout.SOUTH);
        return screen;
    }

    public boolean isBusy() {
        return busy;
    }

    public void setLoading(boolean loading, boolean continuing) {
        if (getContentPane() instanceof PartyPicker) {
            ((PartyPicker) getContentPane()).setLoading(loading);
        }
        if (loading) {
            String message = continuing ? "Loading saved battle..." : "Loading battle...";
            setBusy(true, message);
            loadingScreen.showMessage(message);
            return;
        }
        loadingScreen.hideScreen();
        if (view == null) {
            setBusy(false, "Choose New Game or Continue.");
        } else {
            setBusy(false, continuing ? "Saved battle restored." : "Save to keep your progress.");
        }
    }

    public void showSavedLoadError(Throwable error) {
        prompt("Could not load the saved battle", errorMessage(error), "Close");
    }

    private void setBusy(boolean value, String message) {
        busy = value;
        status.setText(message);
        boolean canUseControls = !busy && view != null;
        save.setEnabled(canUseControls);
        saveAndExit.setEnabled(canUseControls);
        battleLog.setEnabled(canUseControls);
        newGame.setEnabled(!busy);
        boolean canContinue = !busy && view == null && loader.hasSave();
        continueGame.setEnabled(canContinue);
        savedLog.setEnabled(canContinue);
    }

    private void requestSave(boolean exit) {
        if (busy || view == null) {
            return;
        }
        setBusy(true, "Waiting for the current turn to finish...");
        view.atCheckpoint(() -> saveCheckpoint(exit));
    }

    private void saveCheckpoint(boolean exit) {
        if (!ownsSave && saver.hasSave()
                && prompt("Replace saved game", "Replace the previous saved game with this battle?",
                "Replace Save", "Cancel") != 0) {
            resume("Save cancelled.");
            return;
        }
        final SaveGameController.PendingSave pending;
        try {
            pending = saver.capture();
        } catch (RuntimeException error) {
            saveFailed(error);
            return;
        }
        status.setText("Saving game...");
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                pending.write();
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    ownsSave = true;
                    view.markSaved();
                    if (exit) {
                        dispose();
                    } else {
                        resume("Game saved.");
                    }
                } catch (InterruptedException error) {
                    Thread.currentThread().interrupt();
                    saveFailed(error);
                } catch (ExecutionException error) {
                    saveFailed(error.getCause());
                }
            }
        }.execute();
    }

    private void showBattleLog() {
        if (busy || view == null) {
            return;
        }
        setBusy(true, "Waiting for the current turn to finish...");
        view.atCheckpoint(() -> {
            BattleLogViewData log = logs.read();
            status.setText(log.battleEnded ? "Battle ended." : "Battle paused.");
            showLog(log.entries, "Battle Log", null);
            resume(log.battleEnded ? "Battle ended." : "Battle resumed.");
        });
    }

    private void showSavedLog() {
        if (busy) {
            return;
        }
        setBusy(true, "Loading saved combat history...");
        new SwingWorker<BattleLogViewData, Void>() {
            @Override
            protected BattleLogViewData doInBackground() throws Exception {
                return loader.loadLog();
            }

            @Override
            protected void done() {
                try {
                    BattleLogViewData log = get();
                    setBusy(true, "Viewing saved combat history.");
                    showLog(log.entries, "Saved Battle Log", log.subtitle);
                } catch (InterruptedException error) {
                    Thread.currentThread().interrupt();
                    prompt("Could not load the saved log", errorMessage(error), "Close");
                } catch (ExecutionException error) {
                    prompt("Could not load the saved log", errorMessage(error.getCause()), "Close");
                } finally {
                    setBusy(false, "Choose New Game or Continue.");
                }
            }
        }.execute();
    }

    private void showLog(List<String> entries, String title, String subtitle) {
        String text = String.join("\n\n", entries);
        JTextArea history = GameWindowStyle.textArea(text.isEmpty() ? "No combat events yet." : text, 16, 54);
        history.setCaretPosition(history.getDocument().getLength());
        GameWindowStyle.showDialog(this, title, subtitle, GameWindowStyle.scrollPane(history), "Close");
    }

    public void requestExit() {
        if (busy) {
            return;
        }
        if (view == null || !view.hasUnsavedChanges()) {
            dispose();
            return;
        }
        setBusy(true, "Waiting for the current turn to finish...");
        view.atCheckpoint(() -> {
            int answer = prompt("Unsaved progress", "Save your battle before closing?",
                    "Save & Exit", "Exit Without Saving", "Cancel");
            if (answer == 0) {
                saveCheckpoint(true);
            } else if (answer == 1) {
                dispose();
            } else {
                resume("Exit cancelled.");
            }
        });
    }

    private int prompt(String title, String message, String... actions) {
        JTextArea detail = GameWindowStyle.textArea(message, 3, 42);
        return GameWindowStyle.showDialog(this, title, null, GameWindowStyle.scrollPane(detail), actions);
    }

    private void saveFailed(Throwable error) {
        prompt("Could not save the game", errorMessage(error), "Close");
        resume("Save failed.");
    }

    private String errorMessage(Throwable error) {
        return error.getMessage() == null ? error.toString() : error.getMessage();
    }

    private void resume(String message) {
        view.resumeCombat();
        setBusy(false, message);
    }
}
