package interface_adapter.party;

import entity.HeroDefinition;
import entity.FormationBonuses;
import java.util.ArrayList;
import use_case.party_management.PartyOutputBoundary;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Collectors;

public final class PartyPresenter implements PartyOutputBoundary {
    private final PartyViewModel model;
    private final Consumer<List<HeroDefinition>> onStart;

    public PartyPresenter(PartyViewModel model, Consumer<List<HeroDefinition>> onStart) {
        this.model = model;
        this.onStart = onStart;
    }

    public void showRoster(List<HeroDefinition> heroes) {
        model.rows = heroes.stream().map(h -> new PartyViewModel.Row(
                h.id, h.displayName, h.hp, h.attack, h.defense, h.speed))
                .collect(Collectors.toUnmodifiableList());
        model.error = "";
    }

    public void showFormation(FormationBonuses formation) {
        List<String> lines = new ArrayList<>();
        for (HeroDefinition hero : HeroDefinition.values()) {
            int pairs = formation.pairsOf(hero);
            if (pairs > 0) {
                String pairLabel = pairs == 1 ? "pair" : pairs + " pairs";
                lines.add(hero.displayName + " " + pairLabel + "  \u00b7  "
                        + describe(formation.contributionOf(hero)));
            }
        }
        model.synergies = List.copyOf(lines);
        model.combinedBonus = lines.size() > 1 ? "Combined  \u00b7  " + describe(formation) : "";
    }

    private static String describe(FormationBonuses bonuses) {
        List<String> stats = new ArrayList<>();
        addStat(stats, bonuses.attackPercent, "attack");
        addStat(stats, bonuses.defensePercent, "defense");
        addStat(stats, bonuses.speedPercent, "speed");
        addStat(stats, bonuses.skillDamagePercent, "skill damage");
        return String.join(", ", stats);
    }

    private static void addStat(List<String> stats, int percent, String name) {
        if (percent > 0) stats.add("+" + percent + "% " + name);
    }

    public void accepted(List<HeroDefinition> heroes) {
        model.error = "";
        onStart.accept(heroes);
    }

    public void rejected(String message) {
        model.error = message;
    }
}
