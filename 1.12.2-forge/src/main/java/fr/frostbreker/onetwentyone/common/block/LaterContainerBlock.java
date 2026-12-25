package fr.frostbreker.onetwentyone.common.block;

import fr.frostbreker.onetwentyone.common.compat.Props;
import net.minecraft.block.ITileEntityProvider;
import net.minecraft.block.state.IBlockState;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** A block with a block entity. */
public abstract class LaterContainerBlock extends LaterBlock implements ITileEntityProvider {
    protected LaterContainerBlock(Props props) {
        super(props);
        this.hasTileEntity = true;
    }

    /** Called when the block is replaced by another one: the block entity goes with it. */
    @Override
    public void onRemove(IBlockState state, World level, BlockPos pos, IBlockState next, boolean moved) {
        super.onRemove(state, level, pos, next, moved);
        if (state.getBlock() != next.getBlock()) {
            level.removeTileEntity(pos);
        }
    }

    @Override
    public boolean eventReceived(IBlockState state, World level, BlockPos pos, int id, int value) {
        TileEntity entity = level.getTileEntity(pos);
        return entity != null && entity.receiveClientEvent(id, value);
    }
}
