package fr.frostbreker.onetwentyone.init;

import net.minecraft.tileentity.BannerPattern;

/**
 * Vanilla 1.21 flow and guster banner patterns. 1.16.5 banner pattern locations take no namespace,
 * so the textures sit at minecraft:entity/banner/onetwentyone_flow (and shield).
 */
public final class ModBannerPatterns {
    public static final BannerPattern FLOW = BannerPattern.create("ONETWENTYONE_FLOW", "onetwentyone_flow", "otoflw", true);
    public static final BannerPattern GUSTER = BannerPattern.create("ONETWENTYONE_GUSTER", "onetwentyone_guster", "otogus", true);

    private ModBannerPatterns() {
    }
}
