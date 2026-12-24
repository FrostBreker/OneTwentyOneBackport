package fr.frostbreker.onetwentyone.compat;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.server.ServerWorld;

import java.util.Optional;
import java.util.Random;

/** Copper that turns to the next age with time: faster beside older copper, and never beside younger one. */
public interface WeatheringCopper {
    int SCAN_DISTANCE = 4;
    float TRY = 0.05688889F;

    WeatherState getAge();

    Optional<BlockState> getNext(BlockState state);

    default void onRandomTick(BlockState state, ServerWorld level, BlockPos pos, Random random) {
        if (random.nextFloat() < TRY) {
            this.age(state, level, pos, random);
        }
    }

    default void age(BlockState state, ServerWorld level, BlockPos pos, Random random) {
        int mine = this.getAge().ordinal();
        int same = 0;
        int older = 0;
        for (BlockPos near : BlockPos.withinManhattan(pos, SCAN_DISTANCE, SCAN_DISTANCE, SCAN_DISTANCE)) {
            if (near.distManhattan(pos) > SCAN_DISTANCE) {
                break;
            }
            int other = near.equals(pos) ? -1 : ageOf(level.getBlockState(near).getBlock());
            if (other >= 0) {
                if (other < mine) {
                    return;
                }
                if (other > mine) {
                    older++;
                } else {
                    same++;
                }
            }
        }
        float share = (float) (older + 1) / (float) (older + same + 1);
        if (random.nextFloat() < share * share * (mine == 0 ? 0.75F : 1.0F)) {
            this.getNext(state).ifPresent(next -> level.setBlockAndUpdate(pos, next));
        }
    }

    /** The age of unwaxed copper of this mod or of Caves and Cliffs Backport, and -1 for any other block. */
    static int ageOf(Block block) {
        return block instanceof WeatheringCopper ? ((WeatheringCopper) block).getAge().ordinal() : CliffsCopper.ageOf(block);
    }

    enum WeatherState {
        UNAFFECTED, EXPOSED, WEATHERED, OXIDIZED
    }
}
