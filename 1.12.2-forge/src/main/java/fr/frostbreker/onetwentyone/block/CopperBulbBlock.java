package fr.frostbreker.onetwentyone.block;

import fr.frostbreker.onetwentyone.common.block.LaterBlock;
import fr.frostbreker.onetwentyone.common.compat.Props;
import fr.frostbreker.onetwentyone.init.ModSounds;
import net.minecraft.block.Block;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

/**
 * Minecraft 1.21 Copper Bulb: toggles LIT on rising redstone pulse, emits comparator signal 15 when lit.
 */
public class CopperBulbBlock extends LaterBlock {
    public static final PropertyBool POWERED = PropertyBool.create("powered");
    public static final PropertyBool LIT = PropertyBool.create("lit");

    public CopperBulbBlock(Props properties) {
        super(properties);
        this.setDefaultState(this.getDefaultState().withProperty(LIT, false).withProperty(POWERED, false));
    }

    @Override
    public void onPlace(IBlockState state, World level, BlockPos pos, IBlockState oldState, boolean movedByPiston) {
        if (oldState.getBlock() != state.getBlock() && level instanceof WorldServer serverLevel) {
            this.checkAndFlip(state, serverLevel, pos);
        }
    }

    @Override
    public void neighborChanged(IBlockState state, World level, BlockPos pos, Block neighborBlock, BlockPos neighborPos, boolean movedByPiston) {
        if (level instanceof WorldServer serverLevel) {
            this.checkAndFlip(state, serverLevel, pos);
        }
    }

    public void checkAndFlip(IBlockState state, WorldServer level, BlockPos pos) {
        boolean hasSignal = level.isBlockPowered(pos);
        if (hasSignal != state.getValue(POWERED)) {
            IBlockState updated = state;
            if (!state.getValue(POWERED)) {
                updated = state.cycleProperty(LIT);
                level.playSound(null, pos, updated.getValue(LIT) ? ModSounds.COPPER_BULB_TURN_ON.get() : ModSounds.COPPER_BULB_TURN_OFF.get(), SoundCategory.BLOCKS, 1.0F, 1.0F);
            }
            level.setBlockState(pos, updated.withProperty(POWERED, hasSignal), 3);
        }
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, LIT, POWERED);
    }

    @Override
    public boolean hasComparatorInputOverride(IBlockState state) {
        return true;
    }

    @Override
    public int getComparatorInputOverride(IBlockState state, World level, BlockPos pos) {
        return level.getBlockState(pos).getValue(LIT) ? 15 : 0;
    }
}
