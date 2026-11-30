package view;

import data_access.GameAssets;
import entity.Fighter;
import use_case.Combat;

import java.util.Objects;

public final class AssetAnimationProvider implements AnimationProvider {
    private final GameAssets assets;

    public AssetAnimationProvider(GameAssets assets) {
        this.assets = Objects.requireNonNull(assets);
    }

    @Override
    public GameAssets.Clip effect(Combat.AnimationType type, Fighter fighter) {
        if (type == null || fighter == null) {
            return null;
        }
        switch (type) {
            case ATTACK:
                return fighter.player ? assets.heroAttackEffect : assets.enemyAttackEffect;
            case DEFEND:
                return assets.defendEffect;
            case SKILL:
                GameAssets.Art art = assets.art.get(fighter);
                return art == null ? null : art.skillEffect;
            default:
                return null;
        }
    }
}
