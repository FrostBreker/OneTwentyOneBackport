package fr.frostbreker.onetwentyone.init;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import net.minecraft.entity.item.PaintingType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Minecraft 1.21 Paintings (20 variants).
 */
public final class ModPaintings {
    public static final DeferredRegister<PaintingType> PAINTINGS =
            DeferredRegister.create(ForgeRegistries.PAINTING_TYPES, OneTwentyOneMod.MOD_ID);

    public static final RegistryObject<PaintingType> BAROQUE = register("baroque", 32, 32);
    public static final RegistryObject<PaintingType> HUMBLE = register("humble", 32, 32);
    public static final RegistryObject<PaintingType> MEDITATIVE = register("meditative", 16, 16);
    public static final RegistryObject<PaintingType> PRAIRIE_RIDE = register("prairie_ride", 16, 32);
    public static final RegistryObject<PaintingType> UNPACKED = register("unpacked", 64, 64);
    public static final RegistryObject<PaintingType> BACKYARD = register("backyard", 48, 64);
    public static final RegistryObject<PaintingType> BOUQUET = register("bouquet", 48, 48);
    public static final RegistryObject<PaintingType> CAVEBIRD = register("cavebird", 48, 48);
    public static final RegistryObject<PaintingType> CHANGING = register("changing", 64, 32);
    public static final RegistryObject<PaintingType> COTAN = register("cotan", 48, 48);
    public static final RegistryObject<PaintingType> DENNIS = register("dennis", 48, 48);
    public static final RegistryObject<PaintingType> ENDBOSS = register("endboss", 48, 48);
    public static final RegistryObject<PaintingType> FERN = register("fern", 48, 48);
    public static final RegistryObject<PaintingType> FINDING = register("finding", 64, 32);
    public static final RegistryObject<PaintingType> LOWMIST = register("lowmist", 64, 32);
    public static final RegistryObject<PaintingType> ORB = register("orb", 64, 64);
    public static final RegistryObject<PaintingType> OWLEMONS = register("owlemons", 48, 48);
    public static final RegistryObject<PaintingType> PASSAGE = register("passage", 64, 32);
    public static final RegistryObject<PaintingType> POND = register("pond", 48, 64);
    public static final RegistryObject<PaintingType> SUNFLOWERS = register("sunflowers", 48, 48);
    public static final RegistryObject<PaintingType> TIDES = register("tides", 48, 48);

    private ModPaintings() {
    }

    private static RegistryObject<PaintingType> register(String name, int width, int height) {
        return PAINTINGS.register(name, () -> new PaintingType(width, height));
    }

    public static void register(IEventBus eventBus) {
        PAINTINGS.register(eventBus);
    }
}
