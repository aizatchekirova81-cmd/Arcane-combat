package dev.arcanecombat.combat;

public final class CombatMath {
    public static final float MAX_STAMINA = 100;
    public static final float ATTACK_COST = 15;
    public static final int REGEN_DELAY = 10;
    public static final int COMBO_WINDOW = 35;

    /** Восстановление считается только при ударе, без работы каждый тик. */
    public static float stamina(float stored, long elapsed) {
        return Math.min(MAX_STAMINA, stored + Math.max(0, elapsed - REGEN_DELAY));
    }

    public static int nextCombo(int current, long elapsed, boolean charged) {
        if (!charged) return 0;
        if (elapsed > COMBO_WINDOW || current >= 3) return 1;
        return current + 1;
    }

    public static double damageBonus(int combo) {
        return switch (combo) {
            case 2 -> 0.15;
            case 3 -> 0.40;
            default -> 0.0;
        };
    }
}
