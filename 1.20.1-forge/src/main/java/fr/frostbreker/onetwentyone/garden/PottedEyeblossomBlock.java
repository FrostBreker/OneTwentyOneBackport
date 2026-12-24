package fr.frostbreker.onetwentyone.garden;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.function.Supplier;

/** A potted eyeblossom follows the hours too. */
public class PottedEyeblossomBlock extends FlowerPotBlock {
    private final boolean open;

    public PottedEyeblossomBlock(boolean open, Supplier<? extends Block> flower, Properties properties) {
        super(() -> (FlowerPotBlock) Blocks.FLOWER_POT, flower, properties);
        this.open = open;
    }

    @Override
    public boolean isRandomlyTicking(BlockState state) {
        return true;
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (EyeblossomBlock.mustChange(level, this.open)) {
            level.setBlock(pos, (this.open ? PaleGarden.POTTED_CLOSED_EYEBLOSSOM : PaleGarden.POTTED_OPEN_EYEBLOSSOM).get().defaultBlockState(), 3);
            EyeblossomBlock.sendParticle(level, pos, random, !this.open);
            level.playSound(null, pos, EyeblossomBlock.longSound(!this.open), SoundSource.BLOCKS, 1.0F, 1.0F);
        }
    }
}
