package fr.frostbreker.onetwentyone.init;

import net.minecraft.tileentity.BannerPattern;

/** Vanilla 1.21 flow and guster banner patterns. The name of the file puts the pictures in the folder of this mod. */
public final class ModBannerPatterns {
    public static final BannerPattern FLOW = BannerPattern.create("ONETWENTYONE_FLOW", "onetwentyone_flow", "onetwentyone_flw", true);
    public static final BannerPattern GUSTER = BannerPattern.create("ONETWENTYONE_GUSTER", "onetwentyone_guster", "onetwentyone_gus", true);

    private ModBannerPatterns() {
    }
}
