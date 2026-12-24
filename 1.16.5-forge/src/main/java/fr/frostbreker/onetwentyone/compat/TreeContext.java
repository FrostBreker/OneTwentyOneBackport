package fr.frostbreker.onetwentyone.compat;

import com.github.bsideup.jabel.Desugar;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.ISeedReader;

import java.util.List;
import java.util.Random;
import java.util.function.BiConsumer;

/** What a tree decorator reads and writes. Later versions of the game have such a class themselves. */
@Desugar
public record TreeContext(ISeedReader level, BiConsumer<BlockPos, BlockState> setter, Random random, List<BlockPos> logs, List<BlockPos> leaves) {
    public boolean isAir(BlockPos pos) {
        return this.level.isStateAtPosition(pos, AbstractBlock.AbstractBlockState::isAir);
    }

    public void setBlock(BlockPos pos, BlockState state) {
        this.setter.accept(pos, state);
    }
}
