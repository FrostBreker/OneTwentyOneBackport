package fr.frostbreker.onetwentyone.init;

import net.minecraft.world.level.block.entity.BannerPattern;

/**
 * Vanilla 1.21 flow and guster banner patterns. In 1.18.2 banner patterns are an enum, extended through Forge;
 * the namespaced file name puts the textures at onetwentyone:entity/banner/flow (and shield).
 */
public final class ModBannerPatterns {
    public static final BannerPattern FLOW = BannerPattern.create("ONETWENTYONE_FLOW", "onetwentyone:flow", "onetwentyone_flw", true);
    public static final BannerPattern GUSTER = BannerPattern.create("ONETWENTYONE_GUSTER", "onetwentyone:guster", "onetwentyone_gus", true);

    private ModBannerPatterns() {
    }
}
