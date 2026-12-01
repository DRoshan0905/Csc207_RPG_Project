package app;

import data_access.GameAssets;
import data_access.GameDataAccessInterface;
import data_access.GameDataAccessObject;
import data_access.JsonGameSaveRepository;
import entity.Battle;
import entity.GameState;
import interface_adapter.SaveLoadController;
import interface_adapter.battle_results.BattleResultsController;
import interface_adapter.battle_results.BattleResultsPresenter;
import interface_adapter.battle_results.BattleResultsViewModel;
import use_case.WaveProgression;
import use_case.battle_results.BattleResultsInteractor;
import use_case.save_load.LoadGameInteractor;
import use_case.save_load.SaveGameInteractor;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.image.BufferedImage;
import java.nio.file.Path;
import java.time.Clock;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.function.Consumer;
import view.BattleView;
import view.BattleResultsView;

public final class GameWindow extends JFrame {
    private static final int RESULTS_DELAY_MS = 1400;
    private final SaveLoadController controller;
    private final JPanel content = new JPanel(new BorderLayout());
    private final JLabel status = new JLabel("Choose New Game or Continue.");
    private final JButton newGame = GameWindowStyle.button("New Game", false);
    private final JButton continueGame = GameWindowStyle.button("Continue", true);
    private final JButton savedLog = GameWindowStyle.button("View Saved Log", false);
    private final JButton save = GameWindowStyle.button("Save", true);
    private final JButton saveAndExit = GameWindowStyle.button("Save & Exit", false);
    private final JButton battleLog = GameWindowStyle.button("Battle Log", false);
    private final JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
    private final GameDataAccessInterface dataAccess = new GameDataAccessObject();
    private GameAssets assets;
    private BattleView view;
    private boolean busy;
    private boolean ownsSave;

    public GameWindow() {
        super("RPG Battle");
        Path saveFile = Path.of(System.getProperty("user.home"), ".rpg-project", "save.json");
        JsonGameSaveRepository repository = new JsonGameSaveRepository(saveFile);
        controller = new SaveLoadController(new SaveGameInteractor(repository, Clock.systemUTC()),
                new LoadGameInteractor(repository));
        setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent event) {
                requestExit();
            }
        });
        newGame.addActionListener(event -> loadBattle(false));
        continueGame.addActionListener(event -> loadBattle(true));
        savedLog.addActionListener(event -> loadSavedLog());
        save.addActionListener(event -> requestSave(false));
        saveAndExit.addActionListener(event -> requestSave(true));
        battleLog.addActionListener(event -> showBattleLog());
        content.setBackground(GameWindowStyle.BACKGROUND);
        toolbar.setBackground(GameWindowStyle.BACKGROUND);
        toolbar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, GameWindowStyle.BORDER));
        toolbar.add(save);
        toolbar.add(saveAndExit);
        toolbar.add(battleLog);
        status.setForeground(GameWindowStyle.MUTED);
        status.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, GameWindowStyle.BORDER),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        content.add(status, BorderLayout.SOUTH);
        setContentPane(content);
        showMenu();
        setMinimumSize(new Dimension(1120, 740));
        pack();
        setLocationRelativeTo(null);
    }

    private void showMenu() {
        JPanel menu = new JPanel(new GridBagLayout());
        menu.setOpaque(false);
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
        content.add(menu, BorderLayout.CENTER);
        updateControls();
    }

    private void updateControls() {
        newGame.setEnabled(!busy);
        continueGame.setEnabled(!busy && controller.hasSave());
        savedLog.setEnabled(!busy && controller.hasSave());
        save.setEnabled(!busy && view != null);
        saveAndExit.setEnabled(!busy && view != null);
        battleLog.setEnabled(!busy && view != null);
    }

    private void setBusy(boolean value, String message) {
        busy = value;
        status.setText(message);
        updateControls();
    }

    private void loadBattle(boolean continuing) {
        if (busy) {
            return;
        }
        setBusy(true, continuing ? "Loading saved battle and assets..." : "Loading characters and animations...");
        background(() -> continuing ? dataAccess.load(controller.load()) : dataAccess.load(), loaded -> {
            ownsSave = continuing;
            showBattle(loaded, continuing);
            setBusy(false, continuing ? "Saved battle restored." : "New battle started. Save to keep your progress.");
        }, error -> fail("Could not load the battle", error));
    }

    private void showBattle(GameAssets loaded, boolean saved) {
        assets = loaded;
        view = Main.createBattleView(loaded, saved, () -> scheduleResults(loaded, view));
        if (saved) {
            view.markSaved();
        }
        if (toolbar.getParent() == null) {
            content.add(toolbar, BorderLayout.NORTH);
        }
        showCenter(view);
        if (loaded.battle.ended) {
            showResults(loaded, view);
        }
    }

    private void showCenter(JComponent panel) {
        Component previous = ((BorderLayout) content.getLayout()).getLayoutComponent(BorderLayout.CENTER);
        content.remove(previous);
        content.add(panel, BorderLayout.CENTER);
        content.revalidate();
        content.repaint();
    }

    private void scheduleResults(GameAssets completed, BattleView finished) {
        Timer delay = new Timer(RESULTS_DELAY_MS, event -> {
            if (isDisplayable() && assets == completed && view == finished) {
                showResults(completed, finished);
            }
        });
        delay.setRepeats(false);
        delay.start();
    }

    private void showResults(GameAssets completed, BattleView finished) {
        if (finished.getWidth() == 0 || finished.getHeight() == 0) {
            finished.setSize(finished.getPreferredSize());
        }
        BufferedImage backdrop = new BufferedImage(
                finished.getWidth(), finished.getHeight(), BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = backdrop.createGraphics();
        finished.paint(graphics);
        graphics.dispose();

        BattleResultsViewModel resultsModel = new BattleResultsViewModel();
        BattleResultsController results = new BattleResultsController(new BattleResultsInteractor(
                completed.battle, completed.inventory, new BattleResultsPresenter(resultsModel),
                completed.itemsUsedAtStart));
        BattleResultsView panel = new BattleResultsView(resultsModel, backdrop,
                this::loadNextWave, () -> loadBattle(false), this::requestExit);
        results.showResults();
        showCenter(panel);
    }

    private void loadNextWave() {
        if (busy || view == null || !view.canAdvanceWave()) {
            return;
        }
        setBusy(true, "Loading the next wave...");
        background(dataAccess::load, loaded -> {
            Battle next = new WaveProgression().nextWave(assets.battle, loaded.battle.enemies);
            loaded.useNextBattle(next, assets);
            showBattle(loaded, false);
            setBusy(false, "Wave " + next.getWave() + " started.");
        }, error -> fail("Could not load the next wave", error));
    }

    private void requestSave(boolean exit) {
        if (busy || view == null) {
            return;
        }
        setBusy(true, "Waiting for the current action to finish...");
        view.atCheckpoint(() -> saveCheckpoint(exit));
    }

    private void saveCheckpoint(boolean exit) {
        if (!ownsSave && controller.hasSave()) {
            int answer = showPrompt("Replace saved game", "Replace the previous saved game with this battle?",
                    "Replace Save", "Cancel");
            if (answer != 0) {
                resume("Save cancelled. The previous save has been kept.");
                return;
            }
        }
        final GameState snapshot;
        try {
            snapshot = controller.capture(assets.battle, assets.backgroundId, assets.inventory, assets.itemsUsedAtStart);
        } catch (RuntimeException error) {
            fail("Could not capture the battle", error);
            return;
        }
        status.setText("Saving game...");
        background(() -> {
            controller.save(snapshot);
            return null;
        }, saved -> {
            ownsSave = true;
            view.markSaved();
            if (exit) {
                dispose();
            } else {
                resume("Game saved.");
            }
        }, error -> fail("Could not save the game; your battle is still open", error));
    }

    private void showBattleLog() {
        if (busy || view == null) {
            return;
        }
        setBusy(true, "Waiting for the current action to finish...");
        view.atCheckpoint(() -> {
            status.setText("Battle paused.");
            showLog(assets.battle.getLog(), "Battle Log", null);
            resume("Battle resumed.");
        });
    }

    private void loadSavedLog() {
        setBusy(true, "Loading saved combat history...");
        background(controller::load, state -> {
            status.setText("Viewing saved combat history.");
            showLog(state.log, "Saved Battle Log", "Saved " + state.savedAt);
            setBusy(false, "Choose New Game or Continue.");
        }, error -> fail("Could not load the saved log", error));
    }

    private void showLog(List<String> entries, String title, String subtitle) {
        String text = String.join("\n\n", entries);
        JTextArea history = GameWindowStyle.textArea(text.isEmpty() ? "No combat events yet." : text, 16, 54);
        history.setCaretPosition(history.getDocument().getLength());
        GameWindowStyle.showDialog(this, title, subtitle, GameWindowStyle.scrollPane(history), "Close");
    }

    private int showPrompt(String title, String message, String... choices) {
        JTextArea detail = GameWindowStyle.textArea(message, 3, 42);
        return GameWindowStyle.showDialog(this, title, null, GameWindowStyle.scrollPane(detail), choices);
    }

    private void requestExit() {
        if (busy) {
            return;
        }
        if (view == null || !view.hasUnsavedChanges()) {
            dispose();
            return;
        }
        setBusy(true, "Waiting for the current action to finish...");
        view.atCheckpoint(() -> {
            int answer = showPrompt("Unsaved progress", "Save your battle before closing?",
                    "Save & Exit", "Exit Without Saving", "Cancel");
            if (answer == 0) {
                saveCheckpoint(true);
            } else if (answer == 1) {
                dispose();
            } else {
                resume("Exit cancelled. Battle resumed.");
            }
        });
    }

    private void resume(String message) {
        if (view != null) {
            view.resumeCombat();
        }
        setBusy(false, message);
    }

    private void fail(String title, Throwable error) {
        String detail = error.getMessage() == null ? error.getClass().getSimpleName() : error.getMessage();
        showPrompt(title, detail, "Close");
        resume(title + ".");
    }

    private <T> void background(Callable<T> work, Consumer<T> success, Consumer<Throwable> failure) {
        new SwingWorker<T, Void>() {
            @Override
            protected T doInBackground() throws Exception {
                return work.call();
            }

            @Override
            protected void done() {
                try {
                    success.accept(get());
                } catch (Exception error) {
                    failure.accept(error.getCause() == null ? error : error.getCause());
                }
            }
        }.execute();
    }
}
