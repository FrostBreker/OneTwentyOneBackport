package fr.frostbreker.onetwentyone.garden.sign;

import fr.frostbreker.onetwentyone.common.compat.BlockItemUseContext;
import fr.frostbreker.onetwentyone.common.compat.ItemProps;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.tileentity.TileEntitySign;
import net.minecraft.util.EnumFacing;

import javax.annotation.Nullable;
import java.util.function.Supplier;

/** Hangs a sign below a block or between walls, whichever the player looks at more. */
public class HangingSignItem extends PaleOakSignItem {
    public HangingSignItem(Supplier<Block> ceiling, Supplier<Block> wall, ItemProps properties) {
        super(ceiling, wall, properties);
    }

    @Override
    protected @Nullable IBlockState stateFor(BlockItemUseContext context) {
        CeilingHangingSignBlock ceiling = (CeilingHangingSignBlock) this.standing.get();
        for (EnumFacing looking : context.getNearestLookingDirections()) {
            if (looking == EnumFacing.UP) {
                IBlockState state = ceiling.getStateForPlacement(context);
                if (ceiling.canSurvive(state, context.getLevel(), context.getClickedPos())) {
                    return state;
                }
            } else if (looking != EnumFacing.DOWN) {
                IBlockState state = ((WallHangingSignBlock) this.wall.get()).getStateForPlacement(context);
                if (state != null) {
                    return state;
                }
            }
        }
        return null;
    }

    @Override
    protected void onPlaced(BlockItemUseContext context, TileEntitySign sign) {
        if (sign instanceof HangingSignBlockEntity hanging && sign.getBlockType() == this.standing.get()) {
            hanging.setAttached(CeilingHangingSignBlock.isAttached(context.getLevel(), context.getClickedPos(), context.getHorizontalDirection(), context.isSecondaryUseActive()));
        }
    }
}
