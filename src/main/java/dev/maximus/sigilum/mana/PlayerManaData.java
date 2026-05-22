package dev.maximus.sigilum.mana;

public final class PlayerManaData {
    public static final double DEFAULT_MANA = 2000.0D;
    public static final double DEFAULT_MAX_MANA = 2000.0D;
    public static final double DEFAULT_REGEN_PER_MINUTE = 60.0D;

    private double mana = DEFAULT_MANA;
    private double maxMana = DEFAULT_MAX_MANA;
    private double regenPerMinute = DEFAULT_REGEN_PER_MINUTE;

    public double mana() {
        return this.mana;
    }

    public double maxMana() {
        return this.maxMana;
    }

    public double regenPerMinute() {
        return this.regenPerMinute;
    }

    public void setMana(double mana) {
        this.mana = clamp(mana, 0.0D, this.maxMana);
    }

    public void setMaxMana(double maxMana) {
        this.maxMana = Math.max(0.0D, maxMana);
        this.mana = clamp(this.mana, 0.0D, this.maxMana);
    }

    public void setRegenPerMinute(double regenPerMinute) {
        this.regenPerMinute = Math.max(0.0D, regenPerMinute);
    }

    public void resetMana() {
        this.mana = this.maxMana;
    }

    public void resetMaxMana() {
        this.maxMana = DEFAULT_MAX_MANA;
        this.mana = clamp(this.mana, 0.0D, this.maxMana);
    }

    public void resetRegenPerMinute() {
        this.regenPerMinute = DEFAULT_REGEN_PER_MINUTE;
    }

    public boolean consume(double amount) {
        if (this.mana < amount) {
            return false;
        }

        this.mana -= amount;
        return true;
    }

    public void tickRegen() {
        this.setMana(this.mana + this.regenPerMinute / 60.0D / 20.0D);
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }
}