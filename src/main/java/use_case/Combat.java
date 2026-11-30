
package use_case;

import entity.Battle;
import entity.Fighter;
import entity.SkillRegistry;
import view.BattleViewModel;

public class Combat {

    public interface InputBoundary {
        void execute(Action action, Fighter target);
    }

    public interface OutputBoundary {
        void success(String message);
        void fail(String message);
    }

    public enum AnimationType {
        ATTACK,
        SKILL,
        DEFEND
    }

    public interface CombatAction {
        void execute(Fighter target);
        AnimationType animationType();
    }

    public static abstract class Action implements CombatAction {

        protected final Battle battle;
        protected final OutputBoundary presenter;

        protected Action(Battle battle, OutputBoundary presenter) {
            this.battle = java.util.Objects.requireNonNull(battle);
            this.presenter = java.util.Objects.requireNonNull(presenter);
        }
    }

    public static abstract class DamagingAction extends Action {

        protected DamagingAction(Battle battle, OutputBoundary presenter) {
            super(battle, presenter);
        }

        protected abstract entity.DamagePolicy damagePolicy(Fighter attacker);

        @Override
        public final void execute(Fighter target) {
            Fighter attacker = battle.current();
            if (attacker == null) {
                presenter.fail("No active fighter.");
                return;
            }
            if (!battle.isValidTarget(attacker, target)) {
                presenter.fail("Choose a living enemy target.");
                return;
            }
            presenter.success(battle.attackWithPolicy(target, damagePolicy(attacker)));
        }
    }

    public static class Attack extends DamagingAction {

        private final entity.DamagePolicy policy;

        public Attack(Battle battle, OutputBoundary presenter) {
            this(battle, presenter, new entity.BasicDamagePolicy());
        }

        public Attack(Battle battle, OutputBoundary presenter,
                      entity.DamagePolicy policy) {
            super(battle, presenter);
            this.policy = java.util.Objects.requireNonNull(policy);
        }

        @Override
        protected entity.DamagePolicy damagePolicy(Fighter attacker) {
            return policy;
        }

        @Override
        public AnimationType animationType() {
            return AnimationType.ATTACK;
        }
    }

    public static class Skill extends DamagingAction {

        private final SkillRegistry skills;

        public Skill(Battle battle, OutputBoundary presenter) {
            this(battle, presenter, new SkillRegistry());
        }

        public Skill(Battle battle, OutputBoundary presenter, SkillRegistry skills) {
            super(battle, presenter);
            this.skills = java.util.Objects.requireNonNull(skills);
        }

        @Override
        protected entity.DamagePolicy damagePolicy(Fighter attacker) {
            return skills.forFighter(attacker);
        }

        @Override
        public AnimationType animationType() {
            return AnimationType.SKILL;
        }
    }

    public static class Defend extends Action {

        public Defend(Battle battle, OutputBoundary presenter) {
            super(battle, presenter);
        }

        @Override
        public void execute(Fighter target) {
            if (battle.current() == null) {
                presenter.fail("No active fighter.");
                return;
            }

            presenter.success(battle.defend());
        }

        @Override
        public AnimationType animationType() {
            return AnimationType.DEFEND;
        }
    }

    public static class Interactor implements InputBoundary {

        @Override
        public void execute(Action action, Fighter target) {
            if (action != null) {
                action.execute(target);
            }
        }
    }

    public static class Controller {

        private final InputBoundary inputBoundary;

        public Controller(InputBoundary inputBoundary) {
            this.inputBoundary = inputBoundary;
        }

        public void execute(Action action, Fighter target) {
            inputBoundary.execute(action, target);
        }
    }

    public static class Presenter implements OutputBoundary {

        private final BattleViewModel viewModel;

        public Presenter(BattleViewModel viewModel) {
            this.viewModel = viewModel;
        }

        @Override
        public void success(String message) {
            viewModel.setMessage(message);
        }

        @Override
        public void fail(String message) {
            viewModel.setMessage(message);
        }
    }
}
