package interface_adapter.combat;

import entity.Battle;
import entity.Fighter;

import java.util.List;

/** Read-only view of the battle state that the battle screen draws from. */
public final class BattleStateViewModel {
    private final Battle battle;
    private final List<Fighter> players;
    private final List<Fighter> enemies;

    public BattleStateViewModel(Battle battle) {
        this.battle = battle;
        players = List.copyOf(battle.getPlayers());
        enemies = List.copyOf(battle.getEnemies());
    }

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
        return battle.isEnded();
    }

    public int wave() {
        return battle.getWave();
    }

    public boolean hasMagePair() {
        return battle.hasMagePair();
    }

    public String prompt() {
        return battle.prompt();
    }

    public List<Fighter> preview(int amount) {
        return battle.preview(amount);
    }
}
