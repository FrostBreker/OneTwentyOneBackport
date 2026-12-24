package fr.frostbreker.onetwentyone.init;

import com.mojang.serialization.Codec;
import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.garden.TrailParticleOption;
import net.minecraft.particles.BasicParticleType;
import net.minecraft.particles.BlockParticleData;
import net.minecraft.particles.ParticleType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public final class ModParticles {
    public static final DeferredRegister<ParticleType<?>> PARTICLES =
            DeferredRegister.create(ForgeRegistries.PARTICLE_TYPES, OneTwentyOneMod.MOD_ID);

    public static final RegistryObject<BasicParticleType> GUST = simple("gust", true);
    public static final RegistryObject<BasicParticleType> SMALL_GUST = simple("small_gust", false);
    public static final RegistryObject<BasicParticleType> GUST_EMITTER_LARGE = simple("gust_emitter_large", true);
    public static final RegistryObject<BasicParticleType> GUST_EMITTER_SMALL = simple("gust_emitter_small", true);
    public static final RegistryObject<BasicParticleType> INFESTED = simple("infested", false);
    public static final RegistryObject<BasicParticleType> ITEM_COBWEB = simple("item_cobweb", false);
    public static final RegistryObject<BasicParticleType> WHITE_SMOKE = simple("white_smoke", false);
    public static final RegistryObject<BasicParticleType> DUST_PLUME = simple("dust_plume", false);
    public static final RegistryObject<BasicParticleType> TRIAL_SPAWNER_DETECTION = simple("trial_spawner_detection", true);
    public static final RegistryObject<BasicParticleType> TRIAL_SPAWNER_DETECTION_OMINOUS = simple("trial_spawner_detection_ominous", true);
    public static final RegistryObject<BasicParticleType> VAULT_CONNECTION = simple("vault_connection", true);
    public static final RegistryObject<BasicParticleType> OMINOUS_SPAWNING = simple("ominous_spawning", true);
    public static final RegistryObject<BasicParticleType> RAID_OMEN = simple("raid_omen", false);
    public static final RegistryObject<BasicParticleType> TRIAL_OMEN = simple("trial_omen", false);

    public static final RegistryObject<ParticleType<BlockParticleData>> DUST_PILLAR = block("dust_pillar");

    // 1.21.5
    public static final RegistryObject<BasicParticleType> FIREFLY = simple("firefly", false);
    public static final RegistryObject<BasicParticleType> TINTED_LEAVES = simple("tinted_leaves", false);

    // 1.21.9
    public static final RegistryObject<BasicParticleType> COPPER_FIRE_FLAME = simple("copper_fire_flame", false);

    // 1.21.4
    public static final RegistryObject<BasicParticleType> PALE_OAK_LEAVES = simple("pale_oak_leaves", false);
    public static final RegistryObject<ParticleType<BlockParticleData>> BLOCK_CRUMBLE = block("block_crumble");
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

    private static RegistryObject<BasicParticleType> simple(String name, boolean always) {
        return PARTICLES.register(name, () -> new BasicParticleType(always));
    }

    @SuppressWarnings("deprecation")
    private static RegistryObject<ParticleType<BlockParticleData>> block(String name) {
        return PARTICLES.register(name, () -> new ParticleType<BlockParticleData>(false, BlockParticleData.DESERIALIZER) {
            @Override
            public Codec<BlockParticleData> codec() {
                return BlockParticleData.codec(this);
            }
        });
    }

    public static void register(IEventBus eventBus) {
        PARTICLES.register(eventBus);
    }
}
