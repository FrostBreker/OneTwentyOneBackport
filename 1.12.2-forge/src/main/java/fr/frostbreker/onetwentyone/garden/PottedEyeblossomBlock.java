package fr.frostbreker.onetwentyone.garden;

import fr.frostbreker.onetwentyone.common.block.PottedPlantBlock;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import java.util.Random;
import java.util.function.Supplier;

/** A potted eyeblossom follows the hours too. */
public class PottedEyeblossomBlock extends PottedPlantBlock {
    private final boolean open;

    public PottedEyeblossomBlock(boolean open, Supplier<? extends Block> flower) {
        super(flower);
        this.open = open;
        this.setTickRandomly(true);
    }

    @Override
    public void updateTick(World level, BlockPos pos, IBlockState state, Random random) {
        if (level instanceof WorldServer server && EyeblossomBlock.mustChange(level, this.open)) {
            level.setBlockState(pos, (this.open ? PaleGarden.POTTED_CLOSED_EYEBLOSSOM : PaleGarden.POTTED_OPEN_EYEBLOSSOM).get().getDefaultState(), 3);
            EyeblossomBlock.sendParticle(server, pos, random, !this.open);
            level.playSound(null, pos, EyeblossomBlock.longSound(!this.open), SoundCategory.BLOCKS, 1.0F, 1.0F);
        }
    }
}
