package fr.frostbreker.onetwentyone.init;

import net.minecraft.tileentity.BannerPattern;
import net.minecraftforge.common.util.EnumHelper;

import java.util.Locale;

/** The flow and guster banner patterns. The name of the file puts the pictures in a folder of the game, so the mod's name is in it. */
public final class ModBannerPatterns {
    public static final BannerPattern FLOW = add("flow", "flw");
    public static final BannerPattern GUSTER = add("guster", "gus");

    private ModBannerPatterns() {
    }

    private static BannerPattern add(String name, String code) {
        return EnumHelper.addEnum(BannerPattern.class, "ONETWENTYONE_" + name.toUpperCase(Locale.ROOT), new Class<?>[]{String.class, String.class},
                "onetwentyone_" + name, "onetwentyone_" + code);
    }
}
