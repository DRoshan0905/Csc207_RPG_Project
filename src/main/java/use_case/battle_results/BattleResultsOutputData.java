package use_case.battle_results;

/** Summary of a finished battle: outcome, wave, turns, items used and heroes left. */
public class BattleResultsOutputData {
    private final boolean victory;
    private final boolean escaped;
    private final int wave;
    private final int turnsTaken;
    private final int itemsUsed;
    private final int heroesStanding;
    private final int heroCount;
    private final int enemiesDefeated;
    private final int enemyCount;

    public BattleResultsOutputData(boolean victory, int wave, int turnsTaken,
                                   int itemsUsed, int heroesStanding, int heroCount,
                                   int enemiesDefeated, int enemyCount) {
        this(victory, false, wave, turnsTaken, itemsUsed, heroesStanding, heroCount,
                enemiesDefeated, enemyCount);
    }

    public BattleResultsOutputData(boolean victory, boolean escaped, int wave, int turnsTaken,
                                   int itemsUsed, int heroesStanding, int heroCount,
                                   int enemiesDefeated, int enemyCount) {
        this.victory = victory;
        this.escaped = escaped;
        this.wave = wave;
        this.turnsTaken = turnsTaken;
        this.itemsUsed = itemsUsed;
        this.heroesStanding = heroesStanding;
        this.heroCount = heroCount;
        this.enemiesDefeated = enemiesDefeated;
        this.enemyCount = enemyCount;
    }

    public boolean isVictory() {
        return victory;
    }

    /** True if the party ran away; neither a victory nor a defeat. */
    public boolean isEscaped() {
        return escaped;
    }

    public int getWave() {
        return wave;
    }

    public int getTurnsTaken() {
        return turnsTaken;
    }

    public int getItemsUsed() {
        return itemsUsed;
    }

    public int getHeroesStanding() {
        return heroesStanding;
    }

    public int getHeroCount() {
        return heroCount;
    }

    public int getEnemiesDefeated() {
        return enemiesDefeated;
    }

    public int getEnemyCount() {
        return enemyCount;
    }
}
