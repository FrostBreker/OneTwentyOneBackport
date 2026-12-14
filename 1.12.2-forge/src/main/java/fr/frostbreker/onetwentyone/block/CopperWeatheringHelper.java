package fr.frostbreker.onetwentyone.block;

import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;

import java.util.Optional;

public final class CopperWeatheringHelper {
    private static final BiMap<Block, Block> NEXT_OXIDATION = HashBiMap.create();
    private static final BiMap<Block, Block> WAXABLES = HashBiMap.create();

    private CopperWeatheringHelper() {}

    public static void registerChain(Block b0, Block b1, Block b2, Block b3) {
        NEXT_OXIDATION.put(b0, b1);
        NEXT_OXIDATION.put(b1, b2);
        NEXT_OXIDATION.put(b2, b3);
    }

    public static void registerWaxable(Block unwaxed, Block waxed) {
        WAXABLES.put(unwaxed, waxed);
    }

    public static Optional<Block> getNextOxidation(Block b) { return Optional.ofNullable(NEXT_OXIDATION.get(b)); }
    public static Optional<Block> getPreviousOxidation(Block b) { return Optional.ofNullable(NEXT_OXIDATION.inverse().get(b)); }
    public static Optional<Block> getWaxed(Block b) { return Optional.ofNullable(WAXABLES.get(b)); }
    public static Optional<Block> getUnwaxed(Block b) { return Optional.ofNullable(WAXABLES.inverse().get(b)); }

    @SuppressWarnings("deprecation")
    public static IBlockState copyMeta(IBlockState oldState, Block newBlock) {
        int meta = oldState.getBlock().getMetaFromState(oldState);
        return newBlock.getStateFromMeta(meta);
    }
}
