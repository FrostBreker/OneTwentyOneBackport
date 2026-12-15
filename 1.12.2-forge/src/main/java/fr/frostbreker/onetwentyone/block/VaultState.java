package fr.frostbreker.onetwentyone.block;

import net.minecraft.util.IStringSerializable;

/** Vanilla 1.21 vault state machine states. */
public enum VaultState implements IStringSerializable {
    INACTIVE("inactive", 6),
    ACTIVE("active", 12),
    UNLOCKING("unlocking", 12),
    EJECTING("ejecting", 12);

    private final String name;
    private final int light;

    VaultState(String name, int light) {
        this.name = name;
        this.light = light;
    }

    @Override
    public String getName() {
        return name;
    }

    public int lightLevel() {
        return light;
    }

    public static VaultState byOrdinal(int ord) {
        VaultState[] vals = values();
        return (ord >= 0 && ord < vals.length) ? vals[ord] : INACTIVE;
    }
}
