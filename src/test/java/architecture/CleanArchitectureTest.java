package architecture;

import data_access.BattleItemDataAccess;
import data_access.EnemyDropsDataAccess;
import interface_adapter.BattleLogController;
import interface_adapter.LoadGameController;
import interface_adapter.SaveGameController;
import interface_adapter.battle_results.BattleResultsController;
import interface_adapter.battle_results.BattleResultsPresenter;
import interface_adapter.enemy_drops.EnemyDropsController;
import interface_adapter.enemy_drops.EnemyDropsPresenter;
import interface_adapter.end_turn.EndTurnController;
import interface_adapter.end_turn.EndTurnPresenter;
import interface_adapter.enemy_turn.EnemyTurnController;
import interface_adapter.enemy_turn.EnemyTurnPresenter;
import interface_adapter.items.UseItemController;
import interface_adapter.items.UseItemPresenter;
import interface_adapter.items.ViewItemsController;
import interface_adapter.items.ViewItemsPresenter;
import interface_adapter.next_turn.NextTurnController;
import interface_adapter.next_turn.NextTurnPresenter;
import interface_adapter.party.PartyController;
import interface_adapter.party.PartyPresenter;
import interface_adapter.run.RunController;
import interface_adapter.run.RunPresenter;
import interface_adapter.status_effects.StatusEffectsController;
import interface_adapter.status_effects.StatusEffectsPresenter;
import org.junit.jupiter.api.Test;
import use_case.ItemDataAccessInterface;
import use_case.WaveProgression;
import use_case.WaveProgressionInputBoundary;
import use_case.battle_log.BattleLogInputBoundary;
import use_case.battle_log.ViewBattleLogInteractor;
import use_case.battle_results.BattleResultsInputBoundary;
import use_case.battle_results.BattleResultsInteractor;
import use_case.battle_results.BattleResultsOutputBoundary;
import use_case.enemy_drops.EnemyDropsDataAccessInterface;
import use_case.enemy_drops.EnemyDropsInputBoundary;
import use_case.enemy_drops.EnemyDropsInteractor;
import use_case.enemy_drops.EnemyDropsOutputBoundary;
import use_case.end_turn.EndTurnInputBoundary;
import use_case.end_turn.EndTurnInteractor;
import use_case.end_turn.EndTurnOutputBoundary;
import use_case.enemy_turn.EnemyTurnInputBoundary;
import use_case.enemy_turn.EnemyTurnInteractor;
import use_case.enemy_turn.EnemyTurnOutputBoundary;
import use_case.next_turn.NextTurnInputBoundary;
import use_case.next_turn.NextTurnInteractor;
import use_case.next_turn.NextTurnOutputBoundary;
import use_case.party_management.HeroRosterData;
import use_case.party_management.PartyInputBoundary;
import use_case.party_management.PartyInteractor;
import use_case.party_management.PartyOutputBoundary;
import use_case.run.RunInputBoundary;
import use_case.run.RunInteractor;
import use_case.run.RunOutputBoundary;
import use_case.save_load.LoadGameInputBoundary;
import use_case.save_load.LoadGameInteractor;
import use_case.save_load.SaveGameInputBoundary;
import use_case.save_load.SaveGameInteractor;
import use_case.status_effects.StatusEffectsInputBoundary;
import use_case.status_effects.StatusEffectsInteractor;
import use_case.status_effects.StatusEffectsOutputBoundary;
import use_case.use_item.UseItemInputBoundary;
import use_case.use_item.UseItemInteractor;
import use_case.use_item.UseItemOutputBoundary;
import use_case.view_items.ViewItemsInputBoundary;
import use_case.view_items.ViewItemsInteractor;
import use_case.view_items.ViewItemsOutputBoundary;

import java.io.IOException;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Clean Architecture checks for the item, run, results, drops, status-effect
 * and next-turn features. DependencyRuleTest covers entity and use_case; these
 * tests cover the outer layers and how each feature's classes are connected.
 */
class CleanArchitectureTest {

    private static final Path SRC = Paths.get("src", "main", "java");

    /** Interactor, input boundary, presenter, output boundary, controller. */
    private static final Class<?>[][] FEATURES = {
            {PartyInteractor.class, PartyInputBoundary.class,
                    PartyPresenter.class, PartyOutputBoundary.class, PartyController.class},
            {UseItemInteractor.class, UseItemInputBoundary.class,
                    UseItemPresenter.class, UseItemOutputBoundary.class, UseItemController.class},
            {ViewItemsInteractor.class, ViewItemsInputBoundary.class,
                    ViewItemsPresenter.class, ViewItemsOutputBoundary.class, ViewItemsController.class},
            {RunInteractor.class, RunInputBoundary.class,
                    RunPresenter.class, RunOutputBoundary.class, RunController.class},
            {BattleResultsInteractor.class, BattleResultsInputBoundary.class,
                    BattleResultsPresenter.class, BattleResultsOutputBoundary.class, BattleResultsController.class},
            {EnemyDropsInteractor.class, EnemyDropsInputBoundary.class,
                    EnemyDropsPresenter.class, EnemyDropsOutputBoundary.class, EnemyDropsController.class},
            {StatusEffectsInteractor.class, StatusEffectsInputBoundary.class,
                    StatusEffectsPresenter.class, StatusEffectsOutputBoundary.class, StatusEffectsController.class},
            {NextTurnInteractor.class, NextTurnInputBoundary.class,
                    NextTurnPresenter.class, NextTurnOutputBoundary.class, NextTurnController.class},
            {EnemyTurnInteractor.class, EnemyTurnInputBoundary.class,
                    EnemyTurnPresenter.class, EnemyTurnOutputBoundary.class, EnemyTurnController.class},
            {EndTurnInteractor.class, EndTurnInputBoundary.class,
                    EndTurnPresenter.class, EndTurnOutputBoundary.class, EndTurnController.class},
    };

    private static final String[] FEATURE_ADAPTERS = {
            "party", "items", "run", "battle_results", "enemy_drops",
            "status_effects", "next_turn", "enemy_turn", "end_turn"};

    // ---------------------------------------------------------------- layers

    @Test
    void interfaceAdaptersDoNotDependOnOuterLayers() throws IOException {
        List<String> bad = importViolations(SRC.resolve("interface_adapter"), "view", "data_access", "app");
        assertTrue(bad.isEmpty(), "interface_adapter imports an outer layer: " + bad);
    }

    @Test
    void dataAccessDoesNotDependOnViewsOrAdapters() throws IOException {
        List<String> bad = importViolations(SRC.resolve("data_access"), "view", "interface_adapter", "app");
        assertTrue(bad.isEmpty(), "data_access imports view, interface_adapter or app: " + bad);
    }

    @Test
    void featureAdaptersOnlySeeUseCaseData() throws IOException {
        List<String> bad = new ArrayList<>();
        for (String feature : FEATURE_ADAPTERS) {
            bad.addAll(importViolations(SRC.resolve("interface_adapter").resolve(feature), "entity"));
        }
        assertTrue(bad.isEmpty(), "adapters should use output data, not entities: " + bad);
    }

    @Test
    void partyOutputAndRosterDataDoNotExposeEntities() {
        for (var method : PartyOutputBoundary.class.getDeclaredMethods()) {
            assertTrue(!method.toGenericString().contains("entity."), method::toGenericString);
        }
        assertTrue(Modifier.isFinal(HeroRosterData.class.getModifiers()));
        for (Field field : HeroRosterData.class.getDeclaredFields()) {
            assertTrue(Modifier.isFinal(field.getModifiers()), field::toString);
            assertTrue(field.getType().isPrimitive() || field.getType() == String.class, field::toString);
        }
    }

    @Test
    void featureViewsOnlyTalkToAdapters() throws IOException {
        List<String> bad = new ArrayList<>();
        String[] views = {"ItemMenuView.java", "BattleResultsView.java", "GameWindow.java", "PartyPicker.java"};
        for (String view : views) {
            bad.addAll(importViolations(SRC.resolve("view").resolve(view), "entity", "use_case", "data_access"));
        }
        assertTrue(bad.isEmpty(), "views should only use controllers and view models: " + bad);
    }

    @Test
    void checkpointAndLogControllersDependOnInputBoundaries() throws NoSuchFieldException {
        assertTrue(SaveGameInputBoundary.class.isAssignableFrom(SaveGameInteractor.class));
        assertTrue(LoadGameInputBoundary.class.isAssignableFrom(LoadGameInteractor.class));
        assertTrue(BattleLogInputBoundary.class.isAssignableFrom(ViewBattleLogInteractor.class));
        assertTrue(WaveProgressionInputBoundary.class.isAssignableFrom(WaveProgression.class));
        assertEquals(SaveGameInputBoundary.class, SaveGameController.class.getDeclaredField("interactor").getType());
        assertEquals(LoadGameInputBoundary.class, LoadGameController.class.getDeclaredField("interactor").getType());
        assertEquals(BattleLogInputBoundary.class, BattleLogController.class.getDeclaredField("interactor").getType());
    }

    @Test
    void viewsNeverChangeGameState() throws IOException {
        Pattern mutation = Pattern.compile(
                "\\bbattle\\s*\\.\\s*(next|escape|attack|attackWithPolicy|defend|recordEvent|carryLogFrom)\\s*\\(");
        List<String> bad = new ArrayList<>();
        for (Path file : javaFiles(SRC.resolve("view"))) {
            List<String> lines = Files.readAllLines(file);
            for (int i = 0; i < lines.size(); i++) {
                String line = lines.get(i).trim();
                if (line.startsWith("//") || line.startsWith("*")) {
                    continue;
                }
                Matcher m = mutation.matcher(line);
                if (m.find()) {
                    bad.add(SRC.relativize(file) + ":" + (i + 1) + " " + line);
                }
            }
        }
        assertTrue(bad.isEmpty(), "views must go through a controller to change the battle: " + bad);
    }

    @Test
    void itemTargetingUsesTheSharedTargetRules() throws IOException {
        String view = new String(Files.readAllBytes(SRC.resolve("view").resolve("BattleView.java")));
        assertTrue(view.contains("TargetRules.item("),
                "items should be targeted with TargetRules.item, like attacks use TargetRules");
        assertTrue(!view.matches("(?s).*TargetRule\\s+\\w+\\s*=\\s*\\(.*"),
                "the view should not build its own targeting rule");
    }

    @Test
    void enemyDecisionsAreNotMadeInTheView() throws IOException {
        String view = new String(Files.readAllBytes(SRC.resolve("view").resolve("BattleView.java")));
        assertTrue(view.contains("enemyTurnController.execute()"),
                "enemy turns should be decided by the EnemyTurn use case");
        assertTrue(!view.contains("ThreadLocalRandom"),
                "the view should not roll random game decisions");
    }

    @Test
    void theEndOfTurnOrderIsDecidedByAUseCase() throws IOException {
        String view = new String(Files.readAllBytes(SRC.resolve("view").resolve("BattleView.java")));
        assertTrue(view.contains("endTurnController.execute()"),
                "the view should end turns through the EndTurn use case");
        for (String step : new String[]{"collectDrops(", "startTurn(", "nextTurnController"}) {
            assertTrue(!view.contains(step), "BattleView should not run end-of-turn step " + step + " itself");
        }
    }

    // ---------------------------------------------------------------- wiring

    @Test
    void boundariesAreInterfaces() {
        for (Class<?>[] f : FEATURES) {
            assertTrue(f[1].isInterface(), f[1].getSimpleName() + " should be an interface");
            assertTrue(f[3].isInterface(), f[3].getSimpleName() + " should be an interface");
        }
        assertTrue(ItemDataAccessInterface.class.isInterface());
        assertTrue(EnemyDropsDataAccessInterface.class.isInterface());
    }

    @Test
    void interactorsImplementTheirInputBoundary() {
        for (Class<?>[] f : FEATURES) {
            assertTrue(f[1].isAssignableFrom(f[0]),
                    f[0].getSimpleName() + " should implement " + f[1].getSimpleName());
        }
    }

    @Test
    void presentersImplementTheirOutputBoundary() {
        for (Class<?>[] f : FEATURES) {
            assertTrue(f[3].isAssignableFrom(f[2]),
                    f[2].getSimpleName() + " should implement " + f[3].getSimpleName());
        }
    }

    @Test
    void controllersOnlyKnowTheInputBoundary() {
        for (Class<?>[] f : FEATURES) {
            for (Field field : f[4].getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                assertEquals(f[1], field.getType(),
                        f[4].getSimpleName() + "." + field.getName()
                                + " should be typed as " + f[1].getSimpleName());
            }
        }
    }

    @Test
    void interactorsOnlyDependOnEntitiesAndInterfaces() {
        for (Class<?>[] f : FEATURES) {
            for (Constructor<?> constructor : f[0].getConstructors()) {
                for (Class<?> type : constructor.getParameterTypes()) {
                    String name = type.getName();
                    boolean ok = type.isPrimitive()
                            || name.startsWith("java.")
                            || name.startsWith("entity.")
                            || (name.startsWith("use_case.") && type.isInterface());
                    assertTrue(ok, f[0].getSimpleName() + " depends on " + name);
                }
            }
        }
    }

    @Test
    void dataAccessImplementsTheUseCasePorts() {
        assertTrue(ItemDataAccessInterface.class.isAssignableFrom(BattleItemDataAccess.class));
        assertTrue(EnemyDropsDataAccessInterface.class.isAssignableFrom(EnemyDropsDataAccess.class));
    }

    @Test
    void battleRenderingDoesNotDependOnStorageOrTheBattleEntity() throws IOException {
        List<String> bad = importViolations(SRC.resolve("view"), "data_access");
        bad.addAll(importViolations(SRC.resolve("view/BattleView.java"), "entity.Battle"));
        assertTrue(bad.isEmpty(), "battle rendering imports storage or the battle entity: " + bad);
    }

    // ---------------------------------------------------------------- helpers

    private static List<String> importViolations(Path root, String... forbidden) throws IOException {
        List<String> found = new ArrayList<>();
        for (Path file : javaFiles(root)) {
            for (String line : Files.readAllLines(file)) {
                String trimmed = line.trim();
                for (String outer : forbidden) {
                    if (trimmed.startsWith("import " + outer + ".") || trimmed.equals("import " + outer + ";")) {
                        found.add(SRC.relativize(file) + ": " + trimmed);
                    }
                }
            }
        }
        return found;
    }

    private static List<Path> javaFiles(Path root) throws IOException {
        if (Files.isRegularFile(root)) {
            return List.of(root);
        }
        try (Stream<Path> files = Files.walk(root)) {
            return files.filter(f -> f.toString().endsWith(".java")).collect(Collectors.toList());
        }
    }
}
