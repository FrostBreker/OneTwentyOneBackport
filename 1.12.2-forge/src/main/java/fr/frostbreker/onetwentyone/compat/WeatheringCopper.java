package fr.frostbreker.onetwentyone.compat;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.Optional;
import java.util.Random;

/** Copper that turns to the next age with time: faster beside older copper, and never beside younger one. */
public interface WeatheringCopper {
    int SCAN_DISTANCE = 4;
    float TRY = 0.05688889F;

    WeatherState getAge();

    Optional<IBlockState> getNext(IBlockState state);

    default void onRandomTick(IBlockState state, World level, BlockPos pos, Random random) {
        if (random.nextFloat() < TRY) {
            this.age(state, level, pos, random);
        }
    }

    default void age(IBlockState state, World level, BlockPos pos, Random random) {
        if (this.isTimeToAge(level, pos, random)) {
            this.getNext(state).ifPresent(next -> level.setBlockState(pos, next));
        }
    }

    /** Looks at the copper around, then throws the dice. */
    default boolean isTimeToAge(World level, BlockPos pos, Random random) {
        int mine = this.getAge().ordinal();
        int same = 0;
        int older = 0;
        for (BlockPos near : BlockPos.getAllInBoxMutable(pos.add(-SCAN_DISTANCE, -SCAN_DISTANCE, -SCAN_DISTANCE), pos.add(SCAN_DISTANCE, SCAN_DISTANCE, SCAN_DISTANCE))) {
            int distance = Math.abs(near.getX() - pos.getX()) + Math.abs(near.getY() - pos.getY()) + Math.abs(near.getZ() - pos.getZ());
            if (distance == 0 || distance > SCAN_DISTANCE || !level.isBlockLoaded(near)) {
                continue;
            }
            int other = ageOf(level.getBlockState(near).getBlock());
            if (other >= 0) {
                if (other < mine) {
                    return false;
                }
                if (other > mine) {
                    older++;
                } else {
                    same++;
                }
            }
        }
        float share = (float) (older + 1) / (float) (older + same + 1);
        return random.nextFloat() < share * share * (mine == 0 ? 0.75F : 1.0F);
    }

    /** The age of unwaxed copper of this mod or of Caves and Cliffs Backport, and -1 for any other block. */
    static int ageOf(Block block) {
        return block instanceof WeatheringCopper ? ((WeatheringCopper) block).getAge().ordinal() : CliffsCopper.ageOf(block);
    }

    enum WeatherState {
        UNAFFECTED, EXPOSED, WEATHERED, OXIDIZED
    }
}
