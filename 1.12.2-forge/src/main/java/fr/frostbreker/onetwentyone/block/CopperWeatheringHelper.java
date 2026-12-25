package fr.frostbreker.onetwentyone.block;

import java.util.List;
import java.util.ArrayList;
import net.minecraft.block.BlockDoor;
import net.minecraft.block.BlockChest;
import fr.frostbreker.onetwentyone.compat.Cliffs;
import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import net.minecraft.block.Block;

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

    public static void registerNext(Block younger, Block older) {
        NEXT_OXIDATION.put(younger, older);
    }

    public static void registerWaxable(Supplier<? extends Block> unwaxed, Supplier<? extends Block> waxed) {
        WAXABLES.put(unwaxed.get(), waxed.get());
    }

    /** Blocks of two halves: a strike of lightning cleans them here, because Caves and Cliffs Backport would clean one half only. */
    public static boolean hasTwoParts(Block block) {
        return block instanceof BlockDoor || block instanceof BlockChest;
    }

    /** Lets the copper of Caves and Cliffs Backport count these blocks among its neighbours, and clean them after lightning. */
    public static void shareWithCliffs() {
        for (Block first : NEXT_OXIDATION.keySet()) {
            if (!NEXT_OXIDATION.containsValue(first) && !hasTwoParts(first)) {
                List<Block> chain = new ArrayList<>();
                for (Block block = first; block != null; block = NEXT_OXIDATION.get(block)) {
                    chain.add(block);
                }
                Cliffs.copper("chain", chain.toArray());
            }
        }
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
