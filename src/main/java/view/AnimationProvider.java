package view;

import rendering.BattleArt;
import entity.Fighter;
import use_case.Combat;

public interface AnimationProvider {
    BattleArt.Clip effect(Combat.AnimationType type, Fighter fighter);
}
