package use_case.encounter;

import entity.Battle;
import entity.EnemyDefinition;
import entity.Fighter;
import entity.HeroDefinition;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntUnaryOperator;

/** Builds the party and draws random enemies and a random background for each wave. */
public final class EncounterInteractor implements EncounterInputBoundary {
    private final IntUnaryOperator nextInt;

    public EncounterInteractor(IntUnaryOperator nextInt) {
        this.nextInt = nextInt;
    }

    @Override
    public Encounter start(final List<String> heroIds) {
        if (heroIds == null || heroIds.isEmpty() || heroIds.size() > 5) {
            throw new IllegalArgumentException("Choose one to five heroes.");
        }
        if (new java.util.HashSet<>(heroIds).size() != heroIds.size()) {
            throw new IllegalArgumentException("Choose each hero only once.");
        }
        List<Fighter> players = new ArrayList<>();
        for (String id : heroIds) {
            HeroDefinition hero = HeroDefinition.findById(id).orElseThrow(
                    () -> new IllegalArgumentException(
                            "Choose heroes from the roster."));
            players.add(hero.createFighter());
        }
        return draw(players, 1);
    }

    /** Prepare base enemies for asset loading; progression runs only after loading succeeds. */
    @Override
    public Encounter prepareNextWave(Battle completed) {
        if (!completed.isVictory()) {
            throw new IllegalArgumentException("Win the current battle before advancing.");
        }
        return draw(completed.getPlayers(), completed.getWave() + 1);
    }

    private Encounter draw(List<Fighter> heroes, int wave) {
        EnemyDefinition[] species = EnemyDefinition.values();
        int slots = wave % 2 == 0 ? 1 : Encounter.ORDINARY_ENEMIES;
        List<Fighter> enemies = new ArrayList<>();
        for (int slot = 0; slot < slots; slot++) {
            enemies.add(species[nextInt.applyAsInt(species.length)].createFighter());
        }
        return new Encounter(new Battle(heroes, enemies, wave), 1 + nextInt.applyAsInt(Encounter.BACKGROUNDS));
    }
}
