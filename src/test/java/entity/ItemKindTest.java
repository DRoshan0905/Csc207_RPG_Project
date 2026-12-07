package entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Tests that each item type reports its kind. */
class ItemKindTest {
    @Test
    void eachItemTypeReportsWhatItDoes() {
        assertEquals(ItemKind.HEALING, new HealingItem("Potion", 30).getKind());
        assertEquals(ItemKind.REVIVE, new ReviveItem("Revive").getKind());
        assertEquals(ItemKind.BUFF, new BuffItem("Iron Skin", Stat.DEFENSE, 30).getKind());
        assertEquals(ItemKind.WEAKEN, new WeakenItem("Hex Orb", Stat.ATTACK, 25).getKind());
        assertEquals(ItemKind.STATUS_EFFECT, new StatusEffectItem("Poison Vial", "Poison",
                () -> new PoisonEffect(8, 3)).getKind());
    }
}
