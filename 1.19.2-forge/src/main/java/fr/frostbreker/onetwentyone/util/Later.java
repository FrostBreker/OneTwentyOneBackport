package fr.frostbreker.onetwentyone.util;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

/** Small methods that the game itself has in later versions. */
public final class Later {
    private static final double REACH = 8.0D;

    private Later() {
    }

    public static ItemStack copyWithCount(ItemStack stack, int count) {
        ItemStack copy = stack.copy();
        copy.setCount(count);
        return copy;
    }

    public static boolean isSameItem(ItemStack first, ItemStack second) {
        return first.is(second.getItem());
    }

    public static void playLocalSound(Level level, BlockPos pos, SoundEvent sound, SoundSource source, float volume, float pitch, boolean delayed) {
        level.playLocalSound(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, sound, source, volume, pitch, delayed);
    }

    public static boolean stillValid(BlockEntity block, Player player) {
        BlockPos pos = block.getBlockPos();
        return block.getLevel() != null && block.getLevel().getBlockEntity(pos) == block
                && player.distanceToSqr(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D) <= REACH * REACH;
    }

    public static void animateWhen(AnimationState animation, boolean running, int time) {
        if (running) {
            animation.startIfStopped(time);
        } else {
            animation.stop();
        }
    }
}
