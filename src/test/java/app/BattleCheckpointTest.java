package app;

import data_access.GameAssets;
import entity.Battle;
import entity.Fighter;
import entity.Inventory;
import org.junit.jupiter.api.Test;
import view.BattleView;

import javax.swing.SwingUtilities;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class BattleCheckpointTest {
    @Test
    void checkpointWaitsForTheAnimatedHitAndTurnAdvancement() throws Exception {
        Fighter hero = new Fighter("Warrior", true, 100, 30, 20, 90, false, "warrior");
        Fighter slime = new Fighter("Slime", false, 50, 15, 8, 60, false, "slime");
        GameAssets assets = new GameAssets();
        assets.battle = new Battle(List.of(hero), List.of(slime));
        assets.inventory = new Inventory();
        BufferedImage sprite = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);
        sprite.setRGB(0, 0, 0xffffffff);
        GameAssets.Art art = new GameAssets.Art();
        art.idle = new GameAssets.Clip(new BufferedImage[]{sprite}, new int[]{20}, .5, 1);
        art.move = art.attack = art.skill = art.idle;
        assets.art.put(hero, art);
        assets.art.put(slime, art);
        AtomicReference<BattleView> panel = new AtomicReference<>();
        CountDownLatch ready = new CountDownLatch(1);
        try {
            SwingUtilities.invokeAndWait(() -> {
                BattleView view = Main.createBattleView(assets, () -> {});
                panel.set(view);
                view.setSize(1080, 640);
                click(view, 900, 60);
                click(view, 130, 390);
                view.atCheckpoint(ready::countDown);
                assertEquals(1, ready.getCount(), "The animation is still running");
            });
            assertTrue(ready.await(5, TimeUnit.SECONDS));
            SwingUtilities.invokeAndWait(() -> {
                assertEquals(24, slime.getHp());
                assertSame(slime, assets.battle.current());
                assertEquals(2, assets.battle.getLog().size());
                assertTrue(panel.get().hasUnsavedChanges());
            });
        } finally {
            if (panel.get() != null) {
                SwingUtilities.invokeAndWait(() -> panel.get().removeNotify());
            }
        }
    }

    private void click(BattleView view, int x, int y) {
        view.dispatchEvent(new MouseEvent(view, MouseEvent.MOUSE_PRESSED,
                System.currentTimeMillis(), 0, x, y, 1, false, MouseEvent.BUTTON1));
    }
}
