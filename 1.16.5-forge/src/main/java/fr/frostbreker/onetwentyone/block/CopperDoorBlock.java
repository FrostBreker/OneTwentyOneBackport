package fr.frostbreker.onetwentyone.block;

import fr.frostbreker.onetwentyone.compat.GameEvent;
import fr.frostbreker.onetwentyone.init.ModSounds;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.state.properties.DoubleBlockHalf;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.Direction;
import net.minecraft.util.Hand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.world.World;

import javax.annotation.Nullable;

/** A door of metal that opens by hand, with sounds of its own. */
public class CopperDoorBlock extends DoorBlock {
    public CopperDoorBlock(Properties properties) {
        super(properties);
    }

    static void play(@Nullable PlayerEntity player, World level, BlockPos pos, SoundEvent sound) {
        level.playSound(player, pos, sound, SoundCategory.BLOCKS, 1.0F, level.random.nextFloat() * 0.1F + 0.9F);
    }

    private static void swing(@Nullable PlayerEntity player, @Nullable Entity cause, World level, BlockPos pos, boolean open) {
        play(player, level, pos, open ? ModSounds.COPPER_DOOR_OPEN.get() : ModSounds.COPPER_DOOR_CLOSE.get());
        GameEvent.post(level, cause, open ? GameEvent.BLOCK_OPEN : GameEvent.BLOCK_CLOSE, pos);
    }

    @Override
    public ActionResultType use(BlockState state, World level, BlockPos pos, PlayerEntity player, Hand hand, BlockRayTraceResult hit) {
        BlockState turned = state.cycle(OPEN);
        level.setBlock(pos, turned, 10);
        swing(player, player, level, pos, turned.getValue(OPEN));
        return ActionResultType.sidedSuccess(level.isClientSide);
    }

    @Override
    public void setOpen(World level, BlockState state, BlockPos pos, boolean open) {
        if (state.is(this) && state.getValue(OPEN) != open) {
            level.setBlock(pos, state.setValue(OPEN, open), 10);
            swing(null, null, level, pos, open);
        }
    }

    @Override
    public void neighborChanged(BlockState state, World level, BlockPos pos, Block neighbor, BlockPos from, boolean moved) {
        boolean powered = level.hasNeighborSignal(pos)
                || level.hasNeighborSignal(pos.relative(state.getValue(HALF) == DoubleBlockHalf.LOWER ? Direction.UP : Direction.DOWN));
        if (!this.defaultBlockState().is(neighbor) && powered != state.getValue(POWERED)) {
            if (powered != state.getValue(OPEN)) {
                swing(null, null, level, pos, powered);
            }
            level.setBlock(pos, state.setValue(POWERED, powered).setValue(OPEN, powered), 2);
        }
    }
}
