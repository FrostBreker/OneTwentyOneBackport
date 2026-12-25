package fr.frostbreker.onetwentyone.init;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import net.minecraft.entity.item.EntityPainting;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.util.EnumHelper;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** The paintings of 1.21. The game draws a painting from a part of one big picture: here a picture of the mod takes its place. */
public final class ModPaintings {
    private static final String PREFIX = "ONETWENTYONE_";
    private static final List<EntityPainting.EnumArt> ALL = new ArrayList<>();

    static {
        add("baroque", 32, 32);
        add("humble", 32, 32);
        add("meditative", 16, 16);
        add("prairie_ride", 16, 32);
        add("unpacked", 64, 64);
        add("backyard", 48, 64);
        add("bouquet", 48, 48);
        add("cavebird", 48, 48);
        add("changing", 64, 32);
        add("cotan", 48, 48);
        add("dennis", 48, 48);
        add("endboss", 48, 48);
        add("fern", 48, 48);
        add("finding", 64, 32);
        add("lowmist", 64, 32);
        add("orb", 64, 64);
        add("owlemons", 48, 48);
        add("passage", 64, 32);
        add("pond", 48, 64);
        add("sunflowers", 48, 48);
        add("tides", 48, 48);
    }

    private ModPaintings() {
    }

    private static void add(String name, int width, int height) {
        ALL.add(EnumHelper.addArt(PREFIX + name.toUpperCase(Locale.ROOT), OneTwentyOneMod.MOD_ID + ":" + name, width, height, 0, 0));
    }

    public static List<EntityPainting.EnumArt> all() {
        return ALL;
    }

    /** The picture of a painting of the mod, or null for the others. */
    @Nullable
    public static ResourceLocation texture(EntityPainting.EnumArt art) {
        return ALL.contains(art) ? OneTwentyOneMod.id("textures/painting/" + art.name().substring(PREFIX.length()).toLowerCase(Locale.ROOT) + ".png") : null;
    }
}
