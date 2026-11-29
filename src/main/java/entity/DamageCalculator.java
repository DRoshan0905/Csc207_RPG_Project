package entity;

public final class DamageCalculator {

    private DamageCalculator() {
    }

    public static int calculate(Fighter attacker, Fighter target) {
        int damage = Math.max(
                1,
                attacker.getAttack() - target.getDefense() / 2
        );

        if (target.isGuarding()) {
            damage = Math.max(1, (damage + 4) / 5);
        }

        return damage;
    }
}