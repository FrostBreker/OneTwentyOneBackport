package fr.frostbreker.onetwentyone.garden.sign;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItemUseContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.WallOrFloorItem;
import net.minecraft.tileentity.SignTileEntity;
import net.minecraft.util.Direction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import javax.annotation.Nullable;

public class HangingSignItem extends WallOrFloorItem {
    public HangingSignItem(Block ceilingBlock, Block wallBlock, Properties properties) {
        super(ceilingBlock, wallBlock, properties);
    }

    @Override
    protected boolean canPlace(BlockItemUseContext context, BlockState state) {
        if (state.getBlock() instanceof WallHangingSignBlock wallHangingSign) {
            if (!wallHangingSign.canPlace(state, context.getLevel(), context.getClickedPos())) {
                return false;
            }
        }
        return super.canPlace(context, state);
    }

    @Nullable
    @Override
    protected BlockState getPlacementState(BlockItemUseContext context) {
        Direction clickedFace = context.getClickedFace();
        if (clickedFace == Direction.DOWN) {
            BlockState ceilingState = this.getBlock().getStateForPlacement(context);
            if (ceilingState != null && this.canPlace(context, ceilingState)) {
                return ceilingState;
            }
        }
        return super.getPlacementState(context);
    }

    @Override
    protected boolean updateCustomBlockEntityTag(BlockPos pos, World level, @Nullable PlayerEntity player, ItemStack stack, BlockState state) {
        boolean flag = super.updateCustomBlockEntityTag(pos, level, player, stack, state);
        if (!level.isClientSide && !flag && player != null) {
            if (level.getBlockEntity(pos) instanceof SignTileEntity signBlockEntity) {
                player.openTextEdit(signBlockEntity);
            }
        }
        return flag;
    }
}
