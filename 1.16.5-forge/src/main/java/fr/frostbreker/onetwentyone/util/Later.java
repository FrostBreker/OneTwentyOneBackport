package fr.frostbreker.onetwentyone.util;

import fr.frostbreker.onetwentyone.entity.AnimationState;
import fr.frostbreker.onetwentyone.mixin.PropertiesAccessor;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.material.MaterialColor;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityPredicate;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.fluid.Fluid;
import net.minecraft.item.AxeItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.state.Property;
import net.minecraft.tags.ITag;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.Direction;
import net.minecraft.util.RegistryKey;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.IWorld;
import net.minecraft.world.World;
import net.minecraftforge.common.ToolType;

import javax.annotation.Nullable;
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
        return Later.is(first, second.getItem());
    }

    /** A shape carries what leans on it with its sides for supports or with its sides for collisions. */
    public static boolean canAttachTo(IBlockReader level, Direction direction, BlockPos pos, BlockState state) {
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

    public static Vector3d relative(Vector3d from, Direction way, double distance) {
        return from.add(way.getStepX() * distance, way.getStepY() * distance, way.getStepZ() * distance);
    }

    public static void playLocalSound(World level, BlockPos pos, SoundEvent sound, SoundCategory source, float volume, float pitch, boolean delayed) {
        level.playLocalSound(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, sound, source, volume, pitch, delayed);
    }

    public static boolean stillValid(TileEntity block, PlayerEntity player) {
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

    // ---- what version 1.16.5 lacks ----

    public static final float DEG_TO_RAD = (float) Math.PI / 180.0F;
    public static final float RAD_TO_DEG = 180.0F / (float) Math.PI;
    public static final float HALF_PI = (float) Math.PI / 2.0F;
    public static final float TWO_PI = (float) Math.PI * 2.0F;
    public static final int FULL_BRIGHT = 15728880;

    public static boolean is(ItemStack stack, Item item) {
        return stack.getItem() == item;
    }

    public static boolean is(ItemStack stack, ITag<Item> tag) {
        return stack.getItem().is(tag);
    }

    @Nullable
    public static Entity firstPassenger(Entity vehicle) {
        return vehicle.getPassengers().isEmpty() ? null : vehicle.getPassengers().get(0);
    }

    /** The same state of another block, as far as that block knows its properties. */
    public static BlockState withPropertiesOf(Block block, BlockState from) {
        BlockState state = block.defaultBlockState();
        for (Property<?> property : from.getProperties()) {
            if (state.hasProperty(property)) {
                state = copyProperty(from, state, property);
            }
        }
        return state;
    }

    private static <T extends Comparable<T>> BlockState copyProperty(BlockState from, BlockState to, Property<T> property) {
        return to.setValue(property, from.getValue(property));
    }

    public static void scheduleTick(IWorld level, BlockPos pos, Block block, int delay) {
        level.getBlockTicks().scheduleTick(pos, block, delay);
    }

    public static void scheduleTick(IWorld level, BlockPos pos, Fluid fluid, int delay) {
        level.getLiquidTicks().scheduleTick(pos, fluid, delay);
    }

    public static boolean isSameItemSameTags(ItemStack first, ItemStack second) {
        return first.getItem() == second.getItem() && ItemStack.tagMatches(first, second);
    }

    public static void clearRestriction(MobEntity mob) {
        mob.restrictTo(BlockPos.ZERO, -1);
    }

    /** The goals of this version run on every tick. */
    public static int halfTicks(int ticks) {
        return ticks;
    }

    public static ItemStack carried(PlayerEntity player) {
        return player.inventory.getCarried();
    }

    public static boolean canAttackUnseen(LivingEntity attacker, LivingEntity target) {
        return new EntityPredicate().range(16.0D).allowUnseeable().test(attacker, target);
    }

    public static boolean isAxe(ItemStack stack) {
        return stack.getItem() instanceof AxeItem || stack.getToolTypes().contains(ToolType.AXE);
    }

    /** From the first number to the one before the second. */
    public static int nextInt(Random random, int from, int to) {
        return from + random.nextInt(to - from);
    }

    public static double square(double number) {
        return number * number;
    }

    public static float square(float number) {
        return number * number;
    }

    public static double horizontalDistance(Vector3d way) {
        return Math.sqrt(way.x * way.x + way.z * way.z);
    }

    public static double distToCenterSqr(BlockPos pos, Vector3d place) {
        return Vector3d.atCenterOf(pos).distanceToSqr(place);
    }

    /** The name of the biome at a place. */
    @Nullable
    public static ResourceLocation biomeAt(IWorld level, BlockPos pos) {
        return level.getBiomeName(pos).map(RegistryKey::location).orElse(null);
    }

    /** Changes the color of a block on maps. */
    public static AbstractBlock.Properties colored(AbstractBlock.Properties properties, MaterialColor color) {
        ((PropertiesAccessor) properties).onetwentyone$setColor(state -> color);
        return properties;
    }

    /** The block that an entity stands on, which may be thinner than a block. */
    public static BlockPos onPos(Entity entity) {
        return new BlockPos(entity.getX(), entity.getY() - 0.2D, entity.getZ());
    }

    public static AxisAlignedBB box(Vector3d center, double size) {
        return new AxisAlignedBB(center, center).inflate(size / 2.0D);
    }
}
