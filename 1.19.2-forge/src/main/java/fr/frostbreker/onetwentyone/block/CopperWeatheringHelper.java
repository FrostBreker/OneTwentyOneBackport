package fr.frostbreker.onetwentyone.block;

import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import net.minecraft.world.level.block.Block;

import java.util.Optional;
import java.util.function.Supplier;

/**
 * Tracks oxidation progression and waxing mappings for all 1.21 Copper blocks.
 */
public final class CopperWeatheringHelper {
    private static final BiMap<Block, Block> NEXT_OXIDATION = HashBiMap.create();
    private static final BiMap<Block, Block> WAXABLES = HashBiMap.create();

    private CopperWeatheringHelper() {
    }

    public static void registerOxidationChain(
            Supplier<? extends Block> unaffected,
            Supplier<? extends Block> exposed,
            Supplier<? extends Block> weathered,
            Supplier<? extends Block> oxidized) {
        NEXT_OXIDATION.put(unaffected.get(), exposed.get());
        NEXT_OXIDATION.put(exposed.get(), weathered.get());
        NEXT_OXIDATION.put(weathered.get(), oxidized.get());
    }

    public static void registerWaxable(Supplier<? extends Block> unwaxed, Supplier<? extends Block> waxed) {
        WAXABLES.put(unwaxed.get(), waxed.get());
    }

    public static Optional<Block> getNextOxidation(Block block) {
        return Optional.ofNullable(NEXT_OXIDATION.get(block));
    }

    public static Optional<Block> getPreviousOxidation(Block block) {
        return Optional.ofNullable(NEXT_OXIDATION.inverse().get(block));
    }

    public static Optional<Block> getWaxed(Block block) {
        return Optional.ofNullable(WAXABLES.get(block));
    }

    public static Optional<Block> getUnwaxed(Block block) {
        return Optional.ofNullable(WAXABLES.inverse().get(block));
    }

    /** True for the exposed, weathered and oxidized blocks, waxed or not. */
    public static boolean isOxidized(Block block) {
        return getPreviousOxidation(getUnwaxed(block).orElse(block)).isPresent();
    }
}
