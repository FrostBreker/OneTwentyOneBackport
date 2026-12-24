package fr.frostbreker.onetwentyone.garden;

import fr.frostbreker.onetwentyone.advancement.Progress;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.RotatedPillarBlock;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Direction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.common.ToolType;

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
    public BlockState getToolModifiedState(BlockState state, World level, BlockPos pos, PlayerEntity player, ItemStack stack, ToolType tool) {
        if (tool == ToolType.AXE && this.stripped != null) {
            return this.stripped.get().defaultBlockState().setValue(AXIS, state.getValue(AXIS));
        }
        return super.getToolModifiedState(state, level, pos, player, stack, tool);
    }

    @Override
    public void setPlacedBy(World level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (level.isClientSide || !(placer instanceof PlayerEntity player)) {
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
