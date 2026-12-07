package interface_adapter.combat;

import entity.Battle;
import entity.Fighter;
import org.junit.jupiter.api.Test;
import use_case.Combat;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertSame;

/** Tests that the combat controller passes the action and target to the use case. */
class CombatControllerTest {

    @Test
    void passesActionAndTargetToUseCase() {
        Fighter hero = new Fighter("Warrior", true, 100, 20, 10, 50);
        Fighter slime = new Fighter("Slime", false, 50, 10, 5, 10);
        Battle battle = new Battle(List.of(hero), List.of(slime));
        Combat.Action attack = new Combat.Attack(battle, new BlankOutput());

        Recorder recorder = new Recorder();
        new CombatController(recorder).execute(attack, slime);

        assertSame(attack, recorder.action);
        assertSame(slime, recorder.target);
    }

    private static final class Recorder implements Combat.InputBoundary {
        Combat.Action action;
        Fighter target;

        @Override
        public void execute(Combat.Action action, Fighter target) {
            this.action = action;
            this.target = target;
        }
    }

    private static final class BlankOutput implements Combat.OutputBoundary {
        @Override
        public void success(String message) {
        }

        @Override
        public void fail(String message) {
        }
    }
}
