package data_access;

import entity.ItemKind;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/** Tests that every item kind has its own effect from the battle effects pack. */
class ItemEffectPathsTest {
    @Test
    void everyItemKindHasAnEffect() {
        for (ItemKind kind : ItemKind.values()) {
            assertTrue(GameDataAccessObject.ITEM_EFFECTS.containsKey(kind), kind.name());
        }
    }

    @Test
    void eachKindLooksDifferent() {
        Set<String> paths = new HashSet<>(GameDataAccessObject.ITEM_EFFECTS.values());
        assertEquals(ItemKind.values().length, paths.size());
    }

    @Test
    void effectsComeFromTheBattleEffectsPack() {
        GameDataAccessObject.ITEM_EFFECTS.values().forEach(path ->
                assertTrue(path.startsWith("fx/") && path.endsWith(".gif"), path));
    }
}
