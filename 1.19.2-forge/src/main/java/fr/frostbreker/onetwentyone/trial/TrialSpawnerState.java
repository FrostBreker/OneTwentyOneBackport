package fr.frostbreker.onetwentyone.trial;

import net.minecraft.util.StringRepresentable;

public enum TrialSpawnerState implements StringRepresentable {
    INACTIVE("inactive", 0, -1.0D),
    WAITING_FOR_PLAYERS("waiting_for_players", 4, 200.0D),
    ACTIVE("active", 8, 1000.0D),
    WAITING_FOR_REWARD_EJECTION("waiting_for_reward_ejection", 8, -1.0D),
    EJECTING_REWARD("ejecting_reward", 8, -1.0D),
    COOLDOWN("cooldown", 0, -1.0D);

    private final String name;
    private final int light;
    private final double spinSpeed;

    TrialSpawnerState(String name, int light, double spinSpeed) {
        this.name = name;
        this.light = light;
        this.spinSpeed = spinSpeed;
    }

    public int lightLevel() {
        return this.light;
    }

    /** The mob turns inside only while the spawner waits or fights. */
    public boolean showsMob() {
        return this.spinSpeed >= 0.0D;
    }

    public double spinSpeed() {
        return this.spinSpeed;
    }

    @Override
    public String getSerializedName() {
        return this.name;
    }
}
