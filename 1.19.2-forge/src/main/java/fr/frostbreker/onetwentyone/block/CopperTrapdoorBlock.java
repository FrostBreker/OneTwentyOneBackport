package fr.frostbreker.onetwentyone.block;

import fr.frostbreker.onetwentyone.init.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;

import javax.annotation.Nullable;

/** A trapdoor of metal that opens by hand, with sounds of its own. */
public class CopperTrapdoorBlock extends TrapDoorBlock {
    public CopperTrapdoorBlock(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        BlockState turned = state.cycle(OPEN);
        level.setBlock(pos, turned, 2);
        if (turned.getValue(WATERLOGGED)) {
            level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        this.playSound(player, level, pos, turned.getValue(OPEN));
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void playSound(@Nullable Player player, Level level, BlockPos pos, boolean open) {
        CopperDoorBlock.play(player, level, pos, open ? ModSounds.COPPER_TRAPDOOR_OPEN.get() : ModSounds.COPPER_TRAPDOOR_CLOSE.get());
        level.gameEvent(player, open ? GameEvent.BLOCK_OPEN : GameEvent.BLOCK_CLOSE, pos);
    }
}
