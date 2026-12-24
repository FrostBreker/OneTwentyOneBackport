package fr.frostbreker.onetwentyone.garden;

import fr.frostbreker.onetwentyone.advancement.Progress;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.ToolAction;
import net.minecraftforge.common.ToolActions;

import javax.annotation.Nullable;
import java.util.function.Supplier;

/** A pale oak log or wood. An axe takes the bark off. */
public class PaleOakLogBlock extends RotatedPillarBlock {
    @Nullable
    private final Supplier<? extends Block> stripped;

    public PaleOakLogBlock(@Nullable Supplier<? extends Block> stripped, Properties properties) {
        super(properties);
        this.stripped = stripped;
    }

    @Nullable
    @Override
    public BlockState getToolModifiedState(BlockState state, UseOnContext context, ToolAction action, boolean simulate) {
        if (action == ToolActions.AXE_STRIP && this.stripped != null && context.getItemInHand().canPerformAction(action)) {
            return this.stripped.get().defaultBlockState().setValue(AXIS, state.getValue(AXIS));
        }
        return super.getToolModifiedState(state, context, action, simulate);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (level.isClientSide || !(placer instanceof Player player)) {
            return;
        }
        for (Direction.AxisDirection side : Direction.AxisDirection.values()) {
            BlockPos heart = pos.relative(Direction.fromAxisAndDirection(state.getValue(AXIS), side));
            BlockState there = level.getBlockState(heart);
            if (there.is(PaleGarden.CREAKING_HEART.get()) && there.getValue(CreakingHeartBlock.AXIS) == state.getValue(AXIS) && CreakingHeartBlock.isRooted(there, level, heart)) {
                Progress.grant(player, "adventure/heart_transplanter");
            }
        }
    }
}
