package fr.frostbreker.onetwentyone.garden;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.FlowerPotBlock;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.server.ServerWorld;

import java.util.Random;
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
    public void randomTick(BlockState state, ServerWorld level, BlockPos pos, Random random) {
        if (EyeblossomBlock.mustChange(level, this.open)) {
            level.setBlock(pos, (this.open ? PaleGarden.POTTED_CLOSED_EYEBLOSSOM : PaleGarden.POTTED_OPEN_EYEBLOSSOM).get().defaultBlockState(), 3);
            EyeblossomBlock.sendParticle(level, pos, random, !this.open);
            level.playSound(null, pos, EyeblossomBlock.longSound(!this.open), SoundCategory.BLOCKS, 1.0F, 1.0F);
        }
    }
}
