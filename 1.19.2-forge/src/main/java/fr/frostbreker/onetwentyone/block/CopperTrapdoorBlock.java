package fr.frostbreker.onetwentyone.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;

/** Copper trapdoor: metal, but opens by hand. */
public class CopperTrapdoorBlock extends TrapDoorBlock {
    public CopperTrapdoorBlock(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        BlockState toggled = state.cycle(OPEN);
        level.setBlock(pos, toggled, 2);
        if (toggled.getValue(WATERLOGGED)) {
            level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        this.playSound(player, level, pos, toggled.getValue(OPEN));
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
