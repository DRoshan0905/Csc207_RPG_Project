package interface_adapter.party;

import entity.HeroDefinition;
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

    public void accepted(List<HeroDefinition> heroes) {
        model.error = "";
        onStart.accept(heroes);
    }

    public void rejected(String message) {
        model.error = message;
    }
}
