package fr.frostbreker.onetwentyone.init;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import net.minecraft.entity.item.PaintingType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public final class ModPaintings {
    public static final DeferredRegister<PaintingType> PAINTINGS =
            DeferredRegister.create(ForgeRegistries.PAINTING_TYPES, OneTwentyOneMod.MOD_ID);

    public static final RegistryObject<PaintingType> BAROQUE = reg("baroque", 32, 32);
    public static final RegistryObject<PaintingType> HUMBLE = reg("humble", 32, 32);
    public static final RegistryObject<PaintingType> MEDITATIVE = reg("meditative", 16, 16);
    public static final RegistryObject<PaintingType> PRAIRIE_RIDE = reg("prairie_ride", 16, 32);
    public static final RegistryObject<PaintingType> UNPACKED = reg("unpacked", 64, 64);
    public static final RegistryObject<PaintingType> BACKYARD = reg("backyard", 48, 64);
    public static final RegistryObject<PaintingType> BOUQUET = reg("bouquet", 48, 48);
    public static final RegistryObject<PaintingType> CAVEBIRD = reg("cavebird", 48, 48);
    public static final RegistryObject<PaintingType> CHANGING = reg("changing", 64, 32);
    public static final RegistryObject<PaintingType> COTAN = reg("cotan", 48, 48);
    public static final RegistryObject<PaintingType> ENDBOSS = reg("endboss", 48, 48);
    public static final RegistryObject<PaintingType> FERN = reg("fern", 48, 48);
    public static final RegistryObject<PaintingType> FINDING = reg("finding", 64, 32);
    public static final RegistryObject<PaintingType> LOWMIST = reg("lowmist", 64, 32);
    public static final RegistryObject<PaintingType> ORB = reg("orb", 64, 64);
    public static final RegistryObject<PaintingType> OWLEMONS = reg("owlemons", 48, 48);
    public static final RegistryObject<PaintingType> PASSAGE = reg("passage", 64, 32);
    public static final RegistryObject<PaintingType> POND = reg("pond", 48, 64);
    public static final RegistryObject<PaintingType> SUNFLOWERS = reg("sunflowers", 48, 48);
    public static final RegistryObject<PaintingType> TIDES = reg("tides", 48, 48);

    private ModPaintings() {}

    private static RegistryObject<PaintingType> reg(String name, int w, int h) {
        return PAINTINGS.register(name, () -> new PaintingType(w, h));
    }

    public static void register(IEventBus eventBus) {
        PAINTINGS.register(eventBus);
    }
}
