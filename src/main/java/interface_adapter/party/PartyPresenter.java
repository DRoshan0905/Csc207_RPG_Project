package interface_adapter.party;

import use_case.party_management.HeroRosterData;
import use_case.party_management.PartyOutputBoundary;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Collectors;

/** Fills the team builder's view model with the roster, or the reason a team was refused. */
public final class PartyPresenter implements PartyOutputBoundary {
    private final PartyViewModel model;
    private final Consumer<List<String>> onStart;

    public PartyPresenter(PartyViewModel model,
                          Consumer<List<String>> onStart) {
        this.model = model;
        this.onStart = onStart;
    }

    @Override
    public void showRoster(final List<HeroRosterData> heroes) {
        model.rows = heroes.stream().map(h -> new PartyViewModel.Row(
                h.getId(), h.getName(), h.getHp(), h.getAttack(),
                h.getDefense(), h.getSpeed()))
                .collect(Collectors.toUnmodifiableList());
        model.error = "";
    }

    @Override
    public void accepted(final List<String> heroIds) {
        model.error = "";
        onStart.accept(List.copyOf(heroIds));
    }

    @Override
    public void rejected(final String message) {
        model.error = message;
    }
}
