package interface_adapter.combat;

import entity.Battle;
import entity.Fighter;
import entity.FormationBonuses;
import entity.HeroDefinition;
import entity.Stat;

import java.util.List;

public final class BattleStateViewModel {
    private final Battle battle;
    private final int attackPairs, defensePairs, speedPairs, skillPairs;
    private final List<Fighter> players;
    private final List<Fighter> enemies;

    public BattleStateViewModel(Battle battle) {
        this.battle = battle;
        int attack = 0, defense = 0, speed = 0, skill = 0;
        for (HeroDefinition hero : HeroDefinition.values()) {
            int count = battle.formation.pairsOf(hero);
            if (count == 0) continue;
            FormationBonuses bonus = battle.formation.contributionOf(hero);
            if (bonus.attackPercent > 0) attack += count;
            if (bonus.defensePercent > 0) defense += count;
            if (bonus.speedPercent > 0) speed += count;
            if (bonus.skillDamagePercent > 0) skill += count;
        }
        attackPairs = attack;
        defensePairs = defense;
        speedPairs = speed;
        skillPairs = skill;
        players = List.copyOf(battle.players);
        enemies = List.copyOf(battle.enemies);
    }

    public int statArrows(Fighter hero, Stat stat) {
        int pairs = stat == Stat.ATTACK ? attackPairs : defensePairs;
        return Math.max(pairs, hero.isBuffed(stat) ? 1 : 0);
    }

    public int speedArrows() { return speedPairs; }

    public int skillArrows() { return skillPairs; }

    public int skillBonusPercent() { return battle.formation.skillDamagePercent; }

    public List<Fighter> players() {
        return players;
    }

    public List<Fighter> enemies() {
        return enemies;
    }

    public Fighter current() {
        return battle.current();
    }

    public boolean isEnded() {
        return battle.ended;
    }

    public int wave() {
        return battle.getWave();
    }

    public String prompt() {
        return battle.prompt();
    }

    public List<Fighter> preview(int amount) {
        return battle.preview(amount);
    }
}
