package fr.frostbreker.onetwentyone.init;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import net.minecraft.world.entity.decoration.PaintingVariant;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * Minecraft 1.21 Paintings (20 variants).
 */
public final class ModPaintings {
    public static final DeferredRegister<PaintingVariant> PAINTINGS =
            DeferredRegister.create(ForgeRegistries.PAINTING_VARIANTS, OneTwentyOneMod.MOD_ID);

    public static final RegistryObject<PaintingVariant> BAROQUE = register("baroque", 32, 32);
    public static final RegistryObject<PaintingVariant> HUMBLE = register("humble", 32, 32);
    public static final RegistryObject<PaintingVariant> MEDITATIVE = register("meditative", 16, 16);
    public static final RegistryObject<PaintingVariant> PRAIRIE_RIDE = register("prairie_ride", 16, 32);
    public static final RegistryObject<PaintingVariant> UNPACKED = register("unpacked", 64, 64);
    public static final RegistryObject<PaintingVariant> BACKYARD = register("backyard", 48, 64);
    public static final RegistryObject<PaintingVariant> BOUQUET = register("bouquet", 48, 48);
    public static final RegistryObject<PaintingVariant> CAVEBIRD = register("cavebird", 48, 48);
    public static final RegistryObject<PaintingVariant> CHANGING = register("changing", 64, 32);
    public static final RegistryObject<PaintingVariant> COTAN = register("cotan", 48, 48);
    public static final RegistryObject<PaintingVariant> DENNIS = register("dennis", 48, 48);
    public static final RegistryObject<PaintingVariant> ENDBOSS = register("endboss", 48, 48);
    public static final RegistryObject<PaintingVariant> FERN = register("fern", 48, 48);
    public static final RegistryObject<PaintingVariant> FINDING = register("finding", 64, 32);
    public static final RegistryObject<PaintingVariant> LOWMIST = register("lowmist", 64, 32);
    public static final RegistryObject<PaintingVariant> ORB = register("orb", 64, 64);
    public static final RegistryObject<PaintingVariant> OWLEMONS = register("owlemons", 48, 48);
    public static final RegistryObject<PaintingVariant> PASSAGE = register("passage", 64, 32);
    public static final RegistryObject<PaintingVariant> POND = register("pond", 48, 64);
    public static final RegistryObject<PaintingVariant> SUNFLOWERS = register("sunflowers", 48, 48);
    public static final RegistryObject<PaintingVariant> TIDES = register("tides", 48, 48);

    private ModPaintings() {
    }

    private static RegistryObject<PaintingVariant> register(String name, int width, int height) {
        return PAINTINGS.register(name, () -> new PaintingVariant(width, height));
    }

    public static void register(IEventBus eventBus) {
        PAINTINGS.register(eventBus);
    }
}
