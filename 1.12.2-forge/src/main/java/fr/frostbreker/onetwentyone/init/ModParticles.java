package fr.frostbreker.onetwentyone.init;

import fr.frostbreker.onetwentyone.common.compat.ParticleType;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.Vec3d;

public final class ModParticles {
    public static final ParticleType GUST = ParticleType.create("gust");
    public static final ParticleType SMALL_GUST = ParticleType.create("small_gust");
    public static final ParticleType GUST_EMITTER_LARGE = ParticleType.create("gust_emitter_large");
    public static final ParticleType GUST_EMITTER_SMALL = ParticleType.create("gust_emitter_small");
    public static final ParticleType INFESTED = ParticleType.create("infested");
    public static final ParticleType ITEM_COBWEB = ParticleType.create("item_cobweb");
    public static final ParticleType WHITE_SMOKE = ParticleType.create("white_smoke");
    public static final ParticleType DUST_PLUME = ParticleType.create("dust_plume");
    public static final ParticleType TRIAL_SPAWNER_DETECTION = ParticleType.create("trial_spawner_detection");
    public static final ParticleType TRIAL_SPAWNER_DETECTION_OMINOUS = ParticleType.create("trial_spawner_detection_ominous");
    public static final ParticleType VAULT_CONNECTION = ParticleType.create("vault_connection");
    public static final ParticleType OMINOUS_SPAWNING = ParticleType.create("ominous_spawning");
    public static final ParticleType RAID_OMEN = ParticleType.create("raid_omen");
    public static final ParticleType TRIAL_OMEN = ParticleType.create("trial_omen");
    /** Takes a block: see {@link #of}. */
    public static final ParticleType DUST_PILLAR = ParticleType.create("dust_pillar");
    // 1.21.5
    public static final ParticleType FIREFLY = ParticleType.create("firefly");
    public static final ParticleType TINTED_LEAVES = ParticleType.create("tinted_leaves");
    // 1.21.9
    public static final ParticleType COPPER_FIRE_FLAME = ParticleType.create("copper_fire_flame");
    // 1.21.4
    public static final ParticleType PALE_OAK_LEAVES = ParticleType.create("pale_oak_leaves");
    /** Takes a block: see {@link #of}. */
    public static final ParticleType BLOCK_CRUMBLE = ParticleType.create("block_crumble");
    /** See {@link #trail}. */
    public static final ParticleType TRAIL = ParticleType.create("trail");

    /** Later versions of the game have these themselves. */
    public static final ParticleType SMALL_FLAME = ParticleType.create("small_flame");
    public static final ParticleType SOUL_FIRE_FLAME = ParticleType.create("soul_fire_flame");

    private ModParticles() {
    }

    /** A particle that looks like a block. */
    public static ParticleType of(ParticleType type, IBlockState state) {
        return type.with(Block.getStateId(state));
    }

    /** A grain that flies to a place, in a given color and time. */
    public static ParticleType trail(Vec3d target, int color, int duration) {
        return TRAIL.with((float) target.x, (float) target.y, (float) target.z, color, duration);
    }

    /** Loads this class, and the particles with it, in the same order on both sides. */
    public static void register() {
    }
}
