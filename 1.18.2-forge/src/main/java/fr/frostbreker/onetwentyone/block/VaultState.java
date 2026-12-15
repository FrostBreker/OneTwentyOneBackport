package fr.frostbreker.onetwentyone.block;

import net.minecraft.util.StringRepresentable;

/** Vanilla 1.21 {@code VaultState}: light 6 when inactive, 12 otherwise. */
public enum VaultState implements StringRepresentable {
    INACTIVE("inactive", 6),
    ACTIVE("active", 12),
    UNLOCKING("unlocking", 12),
    EJECTING("ejecting", 12);

    private final String name;
    private final int lightLevel;

    VaultState(String name, int lightLevel) {
        this.name = name;
        this.lightLevel = lightLevel;
    }

    public int lightLevel() {
        return lightLevel;
    }

    @Override
    public String getSerializedName() {
        return name;
    }
}
