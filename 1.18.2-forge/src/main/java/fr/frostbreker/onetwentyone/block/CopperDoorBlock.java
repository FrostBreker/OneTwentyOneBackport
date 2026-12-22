package fr.frostbreker.onetwentyone.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;

/** Copper door: metal, but opens by hand. */
public class CopperDoorBlock extends DoorBlock {
    private static final int SOUND_OPEN = 1005;
    private static final int SOUND_CLOSE = 1011;

    public CopperDoorBlock(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        BlockState toggled = state.cycle(OPEN);
        boolean open = toggled.getValue(OPEN);
        level.setBlock(pos, toggled, 10);
        level.levelEvent(player, open ? SOUND_OPEN : SOUND_CLOSE, pos, 0);
        level.gameEvent(player, open ? GameEvent.BLOCK_OPEN : GameEvent.BLOCK_CLOSE, pos);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
