package fr.frostbreker.onetwentyone.init;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import net.minecraft.world.entity.decoration.Motive;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * Minecraft 1.21 Paintings (20 variants).
 */
public final class ModPaintings {
    public static final DeferredRegister<Motive> PAINTINGS =
            DeferredRegister.create(ForgeRegistries.PAINTING_TYPES, OneTwentyOneMod.MOD_ID);

    public static final RegistryObject<Motive> BAROQUE = register("baroque", 32, 32);
    public static final RegistryObject<Motive> HUMBLE = register("humble", 32, 32);
    public static final RegistryObject<Motive> MEDITATIVE = register("meditative", 16, 16);
    public static final RegistryObject<Motive> PRAIRIE_RIDE = register("prairie_ride", 16, 32);
    public static final RegistryObject<Motive> UNPACKED = register("unpacked", 64, 64);
    public static final RegistryObject<Motive> BACKYARD = register("backyard", 48, 64);
    public static final RegistryObject<Motive> BOUQUET = register("bouquet", 48, 48);
    public static final RegistryObject<Motive> CAVEBIRD = register("cavebird", 48, 48);
    public static final RegistryObject<Motive> CHANGING = register("changing", 64, 32);
    public static final RegistryObject<Motive> COTAN = register("cotan", 48, 48);
    public static final RegistryObject<Motive> DENNIS = register("dennis", 48, 48);
    public static final RegistryObject<Motive> ENDBOSS = register("endboss", 48, 48);
    public static final RegistryObject<Motive> FERN = register("fern", 48, 48);
    public static final RegistryObject<Motive> FINDING = register("finding", 64, 32);
    public static final RegistryObject<Motive> LOWMIST = register("lowmist", 64, 32);
    public static final RegistryObject<Motive> ORB = register("orb", 64, 64);
    public static final RegistryObject<Motive> OWLEMONS = register("owlemons", 48, 48);
    public static final RegistryObject<Motive> PASSAGE = register("passage", 64, 32);
    public static final RegistryObject<Motive> POND = register("pond", 48, 64);
    public static final RegistryObject<Motive> SUNFLOWERS = register("sunflowers", 48, 48);
    public static final RegistryObject<Motive> TIDES = register("tides", 48, 48);

    private ModPaintings() {
    }

    private static RegistryObject<Motive> register(String name, int width, int height) {
        return PAINTINGS.register(name, () -> new Motive(width, height));
    }

    public static void register(IEventBus eventBus) {
        PAINTINGS.register(eventBus);
    }
}
