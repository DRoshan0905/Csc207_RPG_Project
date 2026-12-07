package data_access;

import entity.Battle;
import entity.Fighter;
import entity.Inventory;

import rendering.BattleArt;
import rendering.BattleArt.Art;
import rendering.BattleArt.Clip;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;

/** Everything one battle needs on screen: the battle, background, sprites, sounds, inventory and icons. */
public class GameAssets {

    public Battle battle;
    public BufferedImage background;
    public int backgroundId;
    public Clip heroAttackEffect;
    public Clip enemyAttackEffect;
    public Clip defendEffect;

    public final Map<Fighter, Art> art = new HashMap<>();

    public Inventory inventory;
    public int itemsUsedAtStart;

    /** What each enemy can drop when defeated. */
    public DropTableCatalog dropTables;

    // Icons by item name.
    public final Map<String, BufferedImage> icons = new HashMap<>();

    // Effect played on an item's target, by item kind ("HEALING", "WEAKEN", ...).
    public final Map<String, Clip> itemEffects = new HashMap<>();

    // Icons for action buttons that have no effect animation (Items, Run).
    public final Map<String, BufferedImage> actionIcons = new HashMap<>();

    public void useNextBattle(Battle next, GameAssets previous) {
        Map<Fighter, Art> nextArt = new HashMap<>();
        for (Fighter hero : next.getPlayers()) {
            nextArt.put(hero, previous.art.get(hero));
        }
        Map<String, Art> bySpecies = new HashMap<>();
        for (Fighter enemy : battle.getEnemies()) {
            bySpecies.put(enemy.assetId, art.get(enemy));
        }
        for (Fighter enemy : next.getEnemies()) {
            nextArt.put(enemy, bySpecies.get(enemy.assetId));
        }
        art.clear();
        art.putAll(nextArt);
        battle = next;
        inventory = previous.inventory;
        itemsUsedAtStart = inventory.getUsedCount();
    }

    public BattleArt visuals() {
        return new BattleArt(background, heroAttackEffect, enemyAttackEffect, defendEffect,
                art, itemEffects, actionIcons);
    }
}
