package entity;

/** Deals a percentage of the fighter's max HP at the start of each of its turns. */
public class PoisonEffect implements StatusEffect {
    private final int percentOfMaxHp;
    private int turnsLeft;

    public PoisonEffect(int percentOfMaxHp, int turns) {
        this.percentOfMaxHp = percentOfMaxHp;
        this.turnsLeft = turns;
    }

    @Override
    public String getName() {
        return "Poison";
    }

    @Override
    public int getTurnsLeft() {
        return turnsLeft;
    }

    BattleSnapshot.PoisonState snapshot() {
        return new BattleSnapshot.PoisonState(percentOfMaxHp, turnsLeft);
    }

    @Override
    public String onTurnStart(Fighter fighter) {
        int damage = Math.max(1, fighter.getMaxHp() * percentOfMaxHp / 100);
        fighter.takeDamage(damage);
        turnsLeft--;

        String message = fighter.name + " takes " + damage + " poison damage.";
        if (!fighter.alive()) {
            message += "\n" + fighter.name + " was defeated!";
        } else if (isExpired()) {
            message += "\nThe poison wore off.";
        }
        return message;
    }
}
