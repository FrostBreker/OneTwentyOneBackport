package fr.frostbreker.onetwentyone.compat;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;
import java.util.Random;
import java.util.function.BiConsumer;

/** What a tree decorator reads and writes. Later versions of the game have such a class themselves. */
public record TreeContext(LevelSimulatedReader level, BiConsumer<BlockPos, BlockState> setter, Random random, List<BlockPos> logs, List<BlockPos> leaves) {
    public boolean isAir(BlockPos pos) {
        return this.level.isStateAtPosition(pos, BlockBehaviour.BlockStateBase::isAir);
    }

    public void setBlock(BlockPos pos, BlockState state) {
        this.setter.accept(pos, state);
    }
}
