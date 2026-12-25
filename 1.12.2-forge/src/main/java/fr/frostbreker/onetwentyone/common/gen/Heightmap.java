package fr.frostbreker.onetwentyone.common.gen;

import fr.frostbreker.onetwentyone.common.compat.C;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;

/** The height types of the later versions, counted from the blocks of the column. */
public enum Heightmap {
    WORLD_SURFACE, WORLD_SURFACE_WG, OCEAN_FLOOR, MOTION_BLOCKING, MOTION_BLOCKING_NO_LEAVES;

    public int height(World level, int x, int z) {
        Chunk chunk = level.getChunk(x >> 4, z >> 4);
        for (int y = chunk.getTopFilledSegment() + 15; y >= 0; y--) {
            IBlockState state = chunk.getBlockState(x, y, z);
            boolean counts = switch (this) {
                case WORLD_SURFACE, WORLD_SURFACE_WG -> !C.isAir(state);
                case OCEAN_FLOOR -> state.getMaterial().blocksMovement();
                case MOTION_BLOCKING -> state.getMaterial().blocksMovement() || state.getMaterial().isLiquid();
                case MOTION_BLOCKING_NO_LEAVES -> state.getMaterial() != Material.LEAVES && (state.getMaterial().blocksMovement() || state.getMaterial().isLiquid());
            };
            if (counts) {
                return y + 1;
            }
        }
        return 0;
    }
}
