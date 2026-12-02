package entity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.StringJoiner;

public class Fighter implements ItemTarget {

    public final String name;
    public final boolean player;

    public final int maxHp;
    public final int attack;
    public final int defense;
    public final int speed;
    private final boolean boss;
    public final String assetId;

    public int hp;
    public boolean guarding;
    private FormationBonuses formation = FormationBonuses.NONE;
    private int wavesCleared;
    private int finishingBlows;
    private int attackBonus;
    private int defenseBonus;
    private int hpBonus;

    private enum Buff {
        ATTACK, DEFENSE, HP
    }

    // How much each stat has been raised by items.
    private final Map<Stat, Integer> boosts =
            new EnumMap<>(Stat.class);

    // Active status effects, in the order they were applied.
    private final List<StatusEffect> effects = new ArrayList<>();

    private final Map<Stat, Integer> reductions =
            new EnumMap<>(Stat.class);

    public Fighter(
            String name,
            boolean player,
            int maxHp,
            int attack,
            int defense,
            int speed) {
        this(name, player, maxHp, attack, defense, speed, false);
    }

    public Fighter(String name, boolean player, int maxHp, int attack, int defense, int speed, boolean boss) {
        this(name, player, maxHp, attack, defense, speed, boss, null);
    }

    public Fighter(String name, boolean player, int maxHp, int attack, int defense, int speed,
                   boolean boss, String assetId) {

        this.name = name;
        this.player = player;
        this.maxHp = maxHp;
        this.attack = attack;
        this.defense = defense;
        this.speed = speed;
        this.boss = boss;
        this.assetId = assetId;

        this.hp = maxHp;
        this.guarding = false;
    }

    void setFormation(FormationBonuses bonuses) {
        formation = bonuses;
    }

    public int getSpeed() {
        return FormationBonuses.increase(speed, formation.speedPercent);
    }

    int applySkillBonus(int damage) {
        return FormationBonuses.increase(damage, formation.skillDamagePercent);
    }

    public boolean isBoss() {
        return boss;
    }

    BattleSnapshot.FighterState snapshot(String id) {
        List<BattleSnapshot.PoisonState> poison = new ArrayList<>();
        for (StatusEffect effect : effects) {
            if (!(effect instanceof PoisonEffect)) {
                throw new IllegalStateException("Cannot save status effect: " + effect.getName());
            }
            poison.add(((PoisonEffect) effect).snapshot());
        }
        return new BattleSnapshot.FighterState(id, assetId, name, player, maxHp, hp, attack,
                defense, speed, alive() && guarding, boss, wavesCleared, finishingBlows,
                attackBonus, defenseBonus, hpBonus, boosts, reductions, poison);
    }

    static Fighter restore(BattleSnapshot.FighterState state) {
        Fighter fighter = new Fighter(state.name, state.player, state.maxHp, state.attack,
                state.defense, state.speed, state.boss, state.assetId);
        fighter.hp = state.hp;
        fighter.guarding = state.guarding;
        fighter.wavesCleared = state.wavesCleared;
        fighter.finishingBlows = state.finishingBlows;
        fighter.attackBonus = state.attackBonus;
        fighter.defenseBonus = state.defenseBonus;
        fighter.hpBonus = state.hpBonus;
        fighter.boosts.putAll(state.boosts);
        fighter.reductions.putAll(state.reductions);
        for (BattleSnapshot.PoisonState poison : state.poison) {
            fighter.addEffect(new PoisonEffect(poison.percentOfMaxHp, poison.turnsLeft));
        }
        return fighter;
    }

    @Override
    public boolean alive() {
        return hp > 0;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public int getHp() {
        return hp;
    }

    @Override
    public int getMaxHp() {
        return maxHp + 5 * wavesCleared + hpBonus;
    }

    public int getFinishingBlows() {
        return finishingBlows;
    }

    String recordFinishingBlow(Random random) {
        finishingBlows++;
        if (finishingBlows % 2 != 0) {
            return "";
        }

        List<Buff> available = new ArrayList<>();
        if (attackBonus < 2) {
            available.add(Buff.ATTACK);
        }
        if (defenseBonus < 2) {
            available.add(Buff.DEFENSE);
        }
        if (hpBonus < 6) {
            available.add(Buff.HP);
        }
        if (available.isEmpty()) {
            return "";
        }

        Buff buff = available.get(random.nextInt(available.size()));
        if (buff == Buff.ATTACK) {
            attackBonus++;
            return name + " gained +1 attack!";
        }
        if (buff == Buff.DEFENSE) {
            defenseBonus++;
            return name + " gained +1 defence!";
        }
        hpBonus += 3;
        restoreHp(3);
        return name + " gained +3 max HP!";
    }

    public void advanceWave() {
        wavesCleared++;
        if (alive()) {
            restoreHp(5);
        }
        stopDefending();
    }

    @Override
    public void restoreHp(int amount) {
        hp = Math.min(getMaxHp(), hp + amount);
    }

    @Override
    public int getStat(Stat stat) {
        int base = getBaseStat(stat);
        int percent = stat == Stat.ATTACK ? formation.attackPercent : formation.defensePercent;
        long effective = (long) FormationBonuses.increase(base, percent)
                + boosts.getOrDefault(stat, 0) - reductions.getOrDefault(stat, 0);
        return (int) Math.min(Integer.MAX_VALUE, effective);
    }

    @Override
    public int getBaseStat(Stat stat) {
        // Includes wave scaling and finishing-blow buffs, but not item effects.
        return stat == Stat.ATTACK
                ? attack + wavesCleared + attackBonus
                : defense + wavesCleared + defenseBonus;
    }

    @Override
    public void lowerStat(Stat stat, int amount) {
        reductions.merge(stat, amount, Integer::sum);
    }

    @Override
    public int getBoost(Stat stat) {
        return boosts.getOrDefault(stat, 0);
    }

    @Override
    public void raiseStat(Stat stat, int amount) {
        boosts.merge(stat, amount, Integer::sum);
    }

    /** Attack after item effects. Use this in damage formulas. */
    public int getAttack() {
        return getStat(Stat.ATTACK);
    }

    /** Defense after item effects. Use this in damage formulas. */
    public int getDefense() {
        return getStat(Stat.DEFENSE);
    }

    @Override
    public void addEffect(StatusEffect effect) {
        effects.add(effect);
    }

    @Override
    public boolean hasEffect(String name) {
        return effects.stream().anyMatch(e -> e.getName().equals(name));
    }

    public List<StatusEffect> getEffects() {
        return Collections.unmodifiableList(effects);
    }

    /**
     * Applies every active effect at the start of this fighter's turn and
     * removes the ones that have run out. Returns what happened, or "".
     */
    public String startTurn() {
        StringJoiner messages = new StringJoiner("\n");
        Iterator<StatusEffect> it = effects.iterator();

        while (it.hasNext() && alive()) {
            StatusEffect effect = it.next();
            messages.add(effect.onTurnStart(this));
            if (effect.isExpired()) {
                it.remove();
            }
        }

        if (!alive()) {
            effects.clear();
        }

        return messages.toString();
    }

    /** True if an item has lowered this stat. */
    public boolean isWeakened(Stat stat) {
        return reductions.getOrDefault(stat, 0) > 0;
    }

    /** True if an item has raised this stat. */
    public boolean isBuffed(Stat stat) {
        return boosts.getOrDefault(stat, 0) > 0;
    }

    public void takeDamage(int damage) {
        hp = Math.max(0, hp - damage);
    }

    public void defend() {
        guarding = true;
    }

    public void stopDefending() {
        guarding = false;
    }
}
