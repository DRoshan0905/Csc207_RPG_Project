package view;

import data_access.GameAssets;
import entity.Fighter;
import use_case.Combat;

public interface AnimationProvider {
    GameAssets.Clip effect(Combat.AnimationType type, Fighter fighter);
}
