package fr.frostbreker.onetwentyone.block;

import fr.frostbreker.onetwentyone.compat.GameEvent;
import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.block.BlockState;
import net.minecraft.block.TrapDoorBlock;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.fluid.Fluids;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.world.World;

import javax.annotation.Nullable;

/** A trapdoor of metal that opens by hand, with sounds of its own. */
public class CopperTrapdoorBlock extends TrapDoorBlock {
    public CopperTrapdoorBlock(Properties properties) {
        super(properties);
    }

    @Override
    public ActionResultType use(BlockState state, World level, BlockPos pos, PlayerEntity player, Hand hand, BlockRayTraceResult hit) {
        BlockState turned = state.cycle(OPEN);
        level.setBlock(pos, turned, 2);
        if (turned.getValue(WATERLOGGED)) {
            Later.scheduleTick(level, pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        this.playSound(player, level, pos, turned.getValue(OPEN));
        return ActionResultType.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void playSound(@Nullable PlayerEntity player, World level, BlockPos pos, boolean open) {
        CopperDoorBlock.play(player, level, pos, open ? ModSounds.COPPER_TRAPDOOR_OPEN.get() : ModSounds.COPPER_TRAPDOOR_CLOSE.get());
        GameEvent.post(level, player, open ? GameEvent.BLOCK_OPEN : GameEvent.BLOCK_CLOSE, pos);
    }
}
