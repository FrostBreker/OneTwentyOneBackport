package fr.frostbreker.onetwentyone.garden;

import net.minecraft.util.IStringSerializable;

public enum CreakingHeartState implements IStringSerializable {
    /** Not between two pale oak logs. */
    UPROOTED("uprooted"),
    DORMANT("dormant"),
    AWAKE("awake");

    private final String name;

    CreakingHeartState(String name) {
        this.name = name;
    }

    @Override
    public String getSerializedName() {
        return this.name;
    }

    @Override
    public String toString() {
        return this.name;
    }
}
