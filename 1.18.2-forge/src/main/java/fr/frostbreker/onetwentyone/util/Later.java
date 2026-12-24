package fr.frostbreker.onetwentyone.util;

import fr.frostbreker.onetwentyone.entity.AnimationState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;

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

    /** A shape carries what leans on it with its sides for supports or with its sides for collisions. */
    public static boolean canAttachTo(BlockGetter level, Direction direction, BlockPos pos, BlockState state) {
        return Block.isFaceFull(state.getBlockSupportShape(level, pos), direction.getOpposite()) || Block.isFaceFull(state.getCollisionShape(level, pos), direction.getOpposite());
    }

    public static <T> List<T> shuffled(T[] values, Random random) {
        List<T> list = new ArrayList<>(Arrays.asList(values));
        Collections.shuffle(list, random);
        return list;
    }

    /** A number around the middle, the closer to it the likelier. */
    public static double triangle(Random random, double middle, double spread) {
        return middle + spread * (random.nextDouble() - random.nextDouble());
    }

    public static Vec3 relative(Vec3 from, Direction way, double distance) {
        return from.add(way.getStepX() * distance, way.getStepY() * distance, way.getStepZ() * distance);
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
