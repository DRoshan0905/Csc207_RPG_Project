package data_access;

import entity.BuffItem;
import entity.HealingItem;
import entity.Inventory;
import entity.Item;
import entity.ReviveItem;
import entity.PoisonEffect;
import entity.Stat;
import entity.StatusEffectItem;
import entity.WeakenItem;

import java.util.LinkedHashMap;
import java.util.Map;

/** The items a party starts with and where their icons are stored. */
public class ItemCatalog {
    private static final String POTIONS =
            "medieval-fantasy/items/food-&-potion/potion.png";
    private static final String ELEMENTS =
            "medieval-fantasy/items/element/elements.png";

    private final Inventory inventory = new Inventory();
    private final Map<String, String> iconPaths = new LinkedHashMap<>();
    private final Map<String, Item> items = new LinkedHashMap<>();

    public ItemCatalog() {
        // To add an item, register it here.
        register(new HealingItem("Potion", 30), 3, POTIONS + "#0");
        register(new HealingItem("Super Potion", 70), 1, POTIONS + "#3");
        register(new ReviveItem("Revive"), 1,
                "medieval-fantasy/hud/full-heart.png");
        register(new BuffItem("Power Tonic", Stat.ATTACK, 25), 2,
                POTIONS + "#1");
        register(new BuffItem("Iron Skin", Stat.DEFENSE, 30), 2,
                POTIONS + "#2");
        register(new WeakenItem("Hex Orb", Stat.ATTACK, 25), 2,
                ELEMENTS + "#7");
        register(new WeakenItem("Rust Powder", Stat.DEFENSE, 30), 2,
                ELEMENTS + "#3");
        register(new StatusEffectItem("Poison Vial", "Poison: 8% HP x3 turns",
                () -> new PoisonEffect(8, 3)), 2, ELEMENTS + "#4");
    }

    private void register(Item item, int quantity, String iconPath) {
        inventory.add(item, quantity);
        iconPaths.put(item.getName(), iconPath);
        items.put(item.getName(), item);
    }

    /** The registered item with this name. */
    public Item item(String name) {
        Item item = items.get(name);
        if (item == null) {
            throw new IllegalArgumentException("No item named " + name);
        }
        return item;
    }

    public Inventory getInventory() {
        return inventory;
    }

    /** Item name to image path; "#n" picks a square from a sheet. */
    public Map<String, String> getIconPaths() {
        return iconPaths;
    }
}
