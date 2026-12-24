package fr.frostbreker.onetwentyone.init;

import com.mojang.serialization.Codec;
import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.garden.TrailParticleOption;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModParticles {
    public static final DeferredRegister<ParticleType<?>> PARTICLES =
            DeferredRegister.create(ForgeRegistries.PARTICLE_TYPES, OneTwentyOneMod.MOD_ID);

    public static final RegistryObject<SimpleParticleType> GUST = simple("gust", true);
    public static final RegistryObject<SimpleParticleType> SMALL_GUST = simple("small_gust", false);
    public static final RegistryObject<SimpleParticleType> GUST_EMITTER_LARGE = simple("gust_emitter_large", true);
    public static final RegistryObject<SimpleParticleType> GUST_EMITTER_SMALL = simple("gust_emitter_small", true);
    public static final RegistryObject<SimpleParticleType> INFESTED = simple("infested", false);
    public static final RegistryObject<SimpleParticleType> ITEM_COBWEB = simple("item_cobweb", false);
    public static final RegistryObject<SimpleParticleType> WHITE_SMOKE = simple("white_smoke", false);
    public static final RegistryObject<SimpleParticleType> DUST_PLUME = simple("dust_plume", false);
    public static final RegistryObject<SimpleParticleType> TRIAL_SPAWNER_DETECTION = simple("trial_spawner_detection", true);
    public static final RegistryObject<SimpleParticleType> TRIAL_SPAWNER_DETECTION_OMINOUS = simple("trial_spawner_detection_ominous", true);
    public static final RegistryObject<SimpleParticleType> VAULT_CONNECTION = simple("vault_connection", true);
    public static final RegistryObject<SimpleParticleType> OMINOUS_SPAWNING = simple("ominous_spawning", true);
    public static final RegistryObject<SimpleParticleType> RAID_OMEN = simple("raid_omen", false);
    public static final RegistryObject<SimpleParticleType> TRIAL_OMEN = simple("trial_omen", false);

    public static final RegistryObject<ParticleType<BlockParticleOption>> DUST_PILLAR = block("dust_pillar");

    // 1.21.5
    public static final RegistryObject<SimpleParticleType> FIREFLY = simple("firefly", false);
    public static final RegistryObject<SimpleParticleType> TINTED_LEAVES = simple("tinted_leaves", false);

    // 1.21.9
    public static final RegistryObject<SimpleParticleType> COPPER_FIRE_FLAME = simple("copper_fire_flame", false);

    // 1.21.4
    public static final RegistryObject<SimpleParticleType> PALE_OAK_LEAVES = simple("pale_oak_leaves", false);
    public static final RegistryObject<ParticleType<BlockParticleOption>> BLOCK_CRUMBLE = block("block_crumble");
    @SuppressWarnings("deprecation")
    public static final RegistryObject<ParticleType<TrailParticleOption>> TRAIL = PARTICLES.register("trail",
            () -> new ParticleType<TrailParticleOption>(false, TrailParticleOption.DESERIALIZER) {
                @Override
                public Codec<TrailParticleOption> codec() {
                    return TrailParticleOption.CODEC;
                }
            });

    private ModParticles() {
    }

    private static RegistryObject<SimpleParticleType> simple(String name, boolean always) {
        return PARTICLES.register(name, () -> new SimpleParticleType(always));
    }

    @SuppressWarnings("deprecation")
    private static RegistryObject<ParticleType<BlockParticleOption>> block(String name) {
        return PARTICLES.register(name, () -> new ParticleType<BlockParticleOption>(false, BlockParticleOption.DESERIALIZER) {
            @Override
            public Codec<BlockParticleOption> codec() {
                return BlockParticleOption.codec(this);
            }
        });
    }

    public static void register(IEventBus eventBus) {
        PARTICLES.register(eventBus);
    }
}
