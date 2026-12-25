package fr.frostbreker.onetwentyone.util;

import fr.frostbreker.onetwentyone.common.compat.C;
import fr.frostbreker.onetwentyone.common.compat.EntityPredicate;
import fr.frostbreker.onetwentyone.common.compat.Props;
import fr.frostbreker.onetwentyone.common.compat.Tag;
import fr.frostbreker.onetwentyone.entity.AnimationState;
import net.minecraft.block.Block;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.state.IBlockState;
import net.minecraft.dispenser.BehaviorDefaultDispenseItem;
import net.minecraft.dispenser.PositionImpl;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityLookHelper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.item.Item;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemStack;
import net.minecraft.network.NetHandlerPlayServer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.ReflectionHelper;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/** Small methods that the game itself has in later versions. */
public final class Later {
    private static final double REACH = 8.0D;
    public static final float DEG_TO_RAD = (float) Math.PI / 180.0F;
    public static final float RAD_TO_DEG = 180.0F / (float) Math.PI;
    public static final float HALF_PI = (float) Math.PI / 2.0F;
    public static final float TWO_PI = (float) Math.PI * 2.0F;
    public static final int FULL_BRIGHT = 15728880;

    private Later() {
    }

    // --- items --------------------------------------------------------------------------------------------------

    public static ItemStack copyWithCount(ItemStack stack, int count) {
        ItemStack copy = stack.copy();
        copy.setCount(count);
        return copy;
    }

    public static boolean is(ItemStack stack, Item item) {
        return stack.getItem() == item;
    }

    public static boolean is(ItemStack stack, Block block) {
        return stack.getItem() == C.asItem(block);
    }

    public static boolean is(ItemStack stack, Tag<Item> tag) {
        return tag.contains(stack);
    }

    public static boolean isSameItem(ItemStack first, ItemStack second) {
        return first.getItem() == second.getItem() && (!first.getHasSubtypes() || first.getMetadata() == second.getMetadata());
    }

    public static boolean isSameItemSameTags(ItemStack first, ItemStack second) {
        return isSameItem(first, second) && ItemStack.areItemStackTagsEqual(first, second);
    }

    public static ItemStack carried(EntityPlayer player) {
        return player.inventory.getItemStack();
    }

    public static boolean isAxe(ItemStack stack) {
        return stack.getItem() instanceof ItemAxe || stack.getItem().getToolClasses(stack).contains("axe");
    }

    // --- blocks -------------------------------------------------------------------------------------------------

    /** Whether the side of a block carries what leans on it. */
    public static boolean canAttachTo(IBlockAccess level, EnumFacing direction, BlockPos pos, IBlockState state) {
        return C.isFaceSturdy(state, level, pos, direction.getOpposite());
    }

    public static boolean stillValid(TileEntity block, EntityPlayer player) {
        BlockPos pos = block.getPos();
        return block.getWorld() != null && block.getWorld().getTileEntity(pos) == block && player.getDistanceSq(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D) <= REACH * REACH;
    }

    /** The same state of another block, as far as that block knows its properties. */
    public static IBlockState withPropertiesOf(Block block, IBlockState from) {
        IBlockState state = block.getDefaultState();
        for (IProperty<?> property : from.getPropertyKeys()) {
            if (state.getPropertyKeys().contains(property)) {
                state = copyProperty(from, state, property);
            }
        }
        return state;
    }

    private static <T extends Comparable<T>> IBlockState copyProperty(IBlockState from, IBlockState to, IProperty<T> property) {
        return to.withProperty(property, from.getValue(property));
    }

    /** The name of a color in the later versions. */
    public static String nameOf(EnumDyeColor color) {
        return color == EnumDyeColor.SILVER ? "light_gray" : color.getName();
    }

    /** Changes the color of a block on maps. */
    public static Props colored(Props properties, MapColor color) {
        return properties.mapColor(color);
    }

    public static ResourceLocation biomeAt(World level, BlockPos pos) {
        return level.getBiome(pos).getRegistryName();
    }

    public static void playLocalSound(World level, BlockPos pos, SoundEvent sound, SoundCategory source, float volume, float pitch, boolean delayed) {
        level.playSound(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, sound, source, volume, pitch, delayed);
    }

    // --- numbers and places -------------------------------------------------------------------------------------

    public static <T> List<T> shuffled(T[] values, Random random) {
        List<T> list = new ArrayList<>(Arrays.asList(values));
        Collections.shuffle(list, random);
        return list;
    }

    /** A number around the middle, the closer to it the likelier. */
    public static double triangle(Random random, double middle, double spread) {
        return middle + spread * (random.nextDouble() - random.nextDouble());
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

    /** The place at a distance on one of the six ways. */
    public static Vec3d offset(Vec3d from, EnumFacing way, double distance) {
        return from.add(way.getXOffset() * distance, way.getYOffset() * distance, way.getZOffset() * distance);
    }

    public static double horizontalDistance(Vec3d way) {
        return Math.sqrt(way.x * way.x + way.z * way.z);
    }

    public static double distToCenterSqr(BlockPos pos, Vec3d place) {
        return C.atCenterOf(pos).squareDistanceTo(place);
    }

    public static AxisAlignedBB box(Vec3d center, double size) {
        return new AxisAlignedBB(center, center).grow(size / 2.0D);
    }

    // --- entities -----------------------------------------------------------------------------------------------

    public static void animateWhen(AnimationState animation, boolean running, int time) {
        if (running) {
            animation.startIfStopped(time);
        } else {
            animation.stop();
        }
    }

    public static @Nullable Entity firstPassenger(Entity vehicle) {
        return vehicle.getPassengers().isEmpty() ? null : vehicle.getPassengers().get(0);
    }

    public static void clearRestriction(EntityCreature mob) {
        mob.detachHome();
    }

    /** The goals of this version run every third tick, but count in ticks. */
    public static int halfTicks(int ticks) {
        return ticks;
    }

    public static boolean canAttackUnseen(EntityLivingBase attacker, EntityLivingBase target) {
        return new EntityPredicate().range(16.0D).allowUnseeable().test(attacker, target);
    }

    /** The block that an entity stands on, which may be thinner than a block. */
    public static BlockPos onPos(Entity entity) {
        return new BlockPos(entity.posX, entity.posY - 0.2D, entity.posZ);
    }

    /** Throws an item up out of a block, as a dispenser does. */
    public static void eject(World level, ItemStack stack, Vec3d place) {
        BehaviorDefaultDispenseItem.doDispense(level, stack, 2, EnumFacing.UP, new PositionImpl(place.x, place.y, place.z));
    }

    // ---- private things of the game ----
    /** Whether the entity wants to jump. Of a player, only the own client knows it. */
    public static boolean isJumping(EntityLivingBase entity) {
        return ReflectionHelper.getPrivateValue(EntityLivingBase.class, entity, "isJumping", "field_70703_bu");
    }

    public static void setLookHelper(EntityLiving mob, EntityLookHelper helper) {
        ReflectionHelper.setPrivateValue(EntityLiving.class, mob, helper, "lookHelper", "field_70749_g");
    }

    /** The server takes the riders of vehicles that float for cheaters, unless somebody tells it now and then that all is well. */
    public static void allowFloating(Entity vehicle) {
        if (vehicle.getControllingPassenger() instanceof EntityPlayerMP player && player.connection != null) {
            ReflectionHelper.setPrivateValue(NetHandlerPlayServer.class, player.connection, 0, "vehicleFloatingTickCount", "field_184346_E");
        }
    }

    /** Moves the legs as fast as the entity goes. */
    public static void swingLimbs(EntityLivingBase entity) {
        entity.prevLimbSwingAmount = entity.limbSwingAmount;
        double x = entity.posX - entity.prevPosX;
        double z = entity.posZ - entity.prevPosZ;
        entity.limbSwingAmount += (Math.min(MathHelper.sqrt(x * x + z * z) * 4.0F, 1.0F) - entity.limbSwingAmount) * 0.4F;
        entity.limbSwing += entity.limbSwingAmount;
    }
}
