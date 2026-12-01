package app;

import data_access.GameAssets;
import data_access.JsonGameSaveRepository;
import entity.GameState;
import interface_adapter.SaveGameController;
import use_case.save_load.SaveGameInteractor;
import view.BattleView;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.nio.file.Path;
import java.time.Clock;
import java.util.concurrent.ExecutionException;

final class GameWindow extends JFrame {
    private final SaveGameController saver;
    private final JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
    private final JLabel status = new JLabel("Save to keep your progress.");
    private final JButton save = GameWindowStyle.button("Save", true);
    private final JButton saveAndExit = GameWindowStyle.button("Save & Exit", false);
    private final JButton battleLog = GameWindowStyle.button("Battle Log", false);
    private GameAssets assets;
    private BattleView view;
    private boolean busy;
    private boolean ownsSave;

    GameWindow() {
        super("RPG Battle");
        Path slot = Path.of(System.getProperty("user.home"), ".rpg-project", "save.json");
        saver = new SaveGameController(new SaveGameInteractor(new JsonGameSaveRepository(slot), Clock.systemUTC()));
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
    }

    void bindBattle(GameAssets battleAssets, BattleView battleView) {
        assets = battleAssets;
        view = battleView;
    }

    void startNewRun() {
        ownsSave = false;
    }

    JPanel withSaveControls(JComponent center) {
        JPanel screen = new JPanel(new BorderLayout());
        screen.setBackground(GameWindowStyle.BACKGROUND);
        screen.add(toolbar, BorderLayout.NORTH);
        screen.add(center, BorderLayout.CENTER);
        screen.add(status, BorderLayout.SOUTH);
        return screen;
    }

    boolean isBusy() {
        return busy;
    }

    void setLoading(boolean loading) {
        setBusy(loading, loading ? "Loading battle..." : "Save to keep your progress.");
    }

    private void setBusy(boolean value, String message) {
        busy = value;
        status.setText(message);
        boolean canUseControls = !busy && view != null;
        save.setEnabled(canUseControls);
        saveAndExit.setEnabled(canUseControls);
        battleLog.setEnabled(canUseControls);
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
        final GameState state;
        try {
            state = saver.capture(assets.battle, assets.backgroundId, assets.inventory, assets.itemsUsedAtStart);
        } catch (RuntimeException error) {
            saveFailed(error);
            return;
        }
        status.setText("Saving game...");
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                saver.save(state);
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
            status.setText(assets.battle.ended ? "Battle ended." : "Battle paused.");
            String text = String.join("\n\n", assets.battle.getLog());
            JTextArea history = GameWindowStyle.textArea(text.isEmpty() ? "No combat events yet." : text, 16, 54);
            history.setCaretPosition(history.getDocument().getLength());
            GameWindowStyle.showDialog(this, "Battle Log", null, GameWindowStyle.scrollPane(history), "Close");
            resume(assets.battle.ended ? "Battle ended." : "Battle resumed.");
        });
    }

    void requestExit() {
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
        prompt("Could not save the game", error.getMessage() == null ? error.toString() : error.getMessage(), "Close");
        resume("Save failed.");
    }

    private void resume(String message) {
        view.resumeCombat();
        setBusy(false, message);
    }
}
