package use_case.party_management;

import entity.HeroDefinition;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Checks a chosen team of one to five distinct heroes and reports pair buffs. */
public final class PartyInteractor implements PartyInputBoundary {
    private static final int MAX_PARTY_SIZE = 5;
    private final List<HeroRosterData> roster =
            Arrays.stream(HeroDefinition.values())
                    .map(hero -> new HeroRosterData(hero.id, hero.displayName,
                            hero.hp, hero.attack, hero.defense, hero.speed))
                    .collect(Collectors.toUnmodifiableList());
    private final PartyOutputBoundary output;

    public PartyInteractor(PartyOutputBoundary output) {
        this.output = output;
    }

    @Override
    public void viewRoster() {
        output.showRoster(roster);
    }

    @Override
    public Map<String, String> activeBuffs(List<String> ids) {
        var heroes = java.util.EnumSet.noneOf(HeroDefinition.class);
        ids.forEach(id -> HeroDefinition.findById(id).ifPresent(heroes::add));
        Map<String, String> buffs = new java.util.LinkedHashMap<>();
        if (HeroDefinition.hasPair(heroes, HeroDefinition.PairType.WARRIOR)) buffs.put("Warrior pair", "+10% ATK");
        if (HeroDefinition.hasPair(heroes, HeroDefinition.PairType.MAGE)) buffs.put("Mage pair", "+10% skill damage");
        return java.util.Collections.unmodifiableMap(buffs);
    }

    @Override
    public void confirm(final List<String> ids) {
        if (ids == null || ids.isEmpty() || ids.size() > MAX_PARTY_SIZE) {
            output.rejected("Choose one to five heroes.");
            return;
        }
        if (new java.util.HashSet<>(ids).size() != ids.size()) {
            output.rejected("Choose each hero only once.");
            return;
        }
        for (String id : ids) {
            if (HeroDefinition.findById(id).isEmpty()) {
                output.rejected("Choose heroes from the roster.");
                return;
            }
        }
        output.accepted(List.copyOf(ids));
    }
}
