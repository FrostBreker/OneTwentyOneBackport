package fr.frostbreker.onetwentyone.init;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.entity.BannerPattern;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

/** Vanilla 1.21 flow and guster banner patterns. */
public final class ModBannerPatterns {
    public static final DeferredRegister<BannerPattern> PATTERNS =
            DeferredRegister.create(Registry.BANNER_PATTERN_REGISTRY, OneTwentyOneMod.MOD_ID);

    public static final RegistryObject<BannerPattern> FLOW = PATTERNS.register("flow", () -> new BannerPattern("flw"));
    public static final RegistryObject<BannerPattern> GUSTER = PATTERNS.register("guster", () -> new BannerPattern("gus"));

    public static final TagKey<BannerPattern> PATTERN_ITEM_FLOW =
            TagKey.create(Registry.BANNER_PATTERN_REGISTRY, new ResourceLocation(OneTwentyOneMod.MOD_ID, "pattern_item/flow"));
    public static final TagKey<BannerPattern> PATTERN_ITEM_GUSTER =
            TagKey.create(Registry.BANNER_PATTERN_REGISTRY, new ResourceLocation(OneTwentyOneMod.MOD_ID, "pattern_item/guster"));

    private ModBannerPatterns() {
    }

    public static void register(IEventBus bus) {
        PATTERNS.register(bus);
    }
}
