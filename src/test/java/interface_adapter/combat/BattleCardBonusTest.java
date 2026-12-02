package interface_adapter.combat;

import entity.*;
import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.stream.Collectors;
import static entity.HeroDefinition.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

class BattleCardBonusTest {
    private BattleStateViewModel cards(HeroDefinition... heroes) {
        return new BattleStateViewModel(new Battle(List.of(heroes).stream()
                .map(HeroDefinition::createFighter).collect(Collectors.toList()),
                List.of(EnemyDefinition.BAT.createFighter())));
    }

    @Test void countsDistinctPairsContributingToEachStat() {
        var cards = cards(WARRIOR, WIZARD, WARRIOR, WIZARD, PALADIN);
        var paladin = cards.players().get(4);
        assertEquals(2, cards.statArrows(paladin, Stat.ATTACK));
        assertEquals(0, cards.statArrows(paladin, Stat.DEFENSE));
        assertEquals(1, cards.skillArrows());
        assertEquals(5, cards.skillBonusPercent());
        assertEquals(0, cards.speedArrows());
        paladin.raiseStat(Stat.ATTACK, 3);
        paladin.raiseStat(Stat.DEFENSE, 2);
        assertEquals(2, cards.statArrows(paladin, Stat.ATTACK));
        assertEquals(1, cards.statArrows(paladin, Stat.DEFENSE));
    }

    @Test void repeatedPairsAndUnrelatedPairsHaveDifferentIndicators() {
        assertEquals(2, cards(BOWMAN, BOWMAN, BOWMAN, BOWMAN).speedArrows());
        assertEquals(2, cards(MAGE, WIZARD, MAGE, WIZARD).skillArrows());
        var split = cards(PALADIN, BOWMAN, BOWMAN, PALADIN);
        assertEquals(1, split.statArrows(split.players().get(0), Stat.DEFENSE));
        assertEquals(1, split.speedArrows());
        assertEquals(0, split.skillArrows());
    }
}
