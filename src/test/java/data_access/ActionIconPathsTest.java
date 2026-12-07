package data_access;

import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/** Tests which asset files the Items and Run buttons use for their icons. */
class ActionIconPathsTest {
    @Test
    void itemsUsesThePotionIcon() {
        assertEquals(Set.of("Items"), GameDataAccessObject.ACTION_ICONS.keySet());
        assertTrue(GameDataAccessObject.ACTION_ICONS.get("Items").contains("potion.png"));
    }

    @Test
    void runUsesAFrameOfTheDashEffect() {
        assertEquals("fx/14.gif", GameDataAccessObject.RUN_ICON_EFFECT);
        assertTrue(GameDataAccessObject.RUN_ICON_FRAME > 0);
    }

    @Test
    void newAssetsStartWithNoActionIcons() {
        assertTrue(new GameAssets().actionIcons.isEmpty());
    }
}
