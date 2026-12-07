package view;

import rendering.BattleArt;
import entity.Fighter;
import use_case.Combat;

import java.util.Objects;

/** Picks attack, skill and defend effects from the loaded battle art. */
public final class AssetAnimationProvider implements AnimationProvider {
    private final BattleArt assets;

    public AssetAnimationProvider(BattleArt assets) {
        this.assets = Objects.requireNonNull(assets);
    }

    @Override
    public BattleArt.Clip effect(Combat.AnimationType type, Fighter fighter) {
        if (type == null || fighter == null) {
            return null;
        }
        switch (type) {
            case ATTACK:
                return fighter.player ? assets.heroAttackEffect : assets.enemyAttackEffect;
            case DEFEND:
                return assets.defendEffect;
            case SKILL:
                BattleArt.Art art = assets.art.get(fighter);
                return art == null ? null : art.skillEffect;
            default:
                return null;
        }
    }
}
