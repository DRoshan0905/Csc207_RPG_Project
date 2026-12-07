package view;

import rendering.BattleArt;
import entity.Fighter;
import use_case.Combat;

/** Supplies the effect animation for a combat action on a fighter. */
public interface AnimationProvider {
    BattleArt.Clip effect(Combat.AnimationType type, Fighter fighter);
}
