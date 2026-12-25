package fr.frostbreker.onetwentyone.common.compat;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.common.gen.Heightmap;
import fr.frostbreker.onetwentyone.network.ModNetwork;
import net.minecraft.advancements.Advancement;
import net.minecraft.block.Block;
import net.minecraft.block.BlockLiquid;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.state.BlockFaceShape;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAITasks;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

import javax.annotation.Nullable;
import java.util.Random;

/** Calls of the later versions that 1.12.2 does not have, as static methods. */
public final class C {
    private C() {
    }

    // ------------------------------------------------------------------ blocks

    public static boolean is(IBlockState state, Block block) {
        return state.getBlock() == block;
    }

    public static boolean is(IBlockState state, Tag<Block> tag) {
        return tag.contains(state);
    }

    public static boolean isAir(IBlockState state) {
        return state.getMaterial() == net.minecraft.block.material.Material.AIR;
    }

    public static FluidState getFluidState(IBlockAccess level, BlockPos pos) {
        return FluidState.of(level.getBlockState(pos));
    }

    public static FluidState getFluidState(IBlockState state) {
        return FluidState.of(state);
    }

    public static boolean isWaterAt(IBlockAccess level, BlockPos pos) {
        return FluidState.of(level.getBlockState(pos)).isWater();
    }

    public static boolean isWaterSource(IBlockAccess level, BlockPos pos) {
        FluidState fluid = FluidState.of(level.getBlockState(pos));
        return fluid.isWater() && fluid.isSource();
    }

    public static boolean isFaceSturdy(IBlockState state, IBlockAccess level, BlockPos pos, EnumFacing face) {
        return state.getBlockFaceShape(level, pos, face) == BlockFaceShape.SOLID;
    }

    /** Whether nothing stands in the way of an entity there. */
    public static boolean isPassable(World level, BlockPos pos) {
        return level.getBlockState(pos).getCollisionBoundingBox(level, pos) == Block.NULL_AABB;
    }

    public static boolean canSurvive(IBlockState state, World level, BlockPos pos) {
        Block block = state.getBlock();
        if (block instanceof Survives survives) {
            return survives.canSurvive(state, level, pos);
        }
        if (block instanceof net.minecraft.block.BlockBush bush) {
            return bush.canBlockStay(level, pos, state);
        }
        return !C.isAir(state) && block.canPlaceBlockAt(level, pos);
    }

    /** Blocks that need a support. */
    public interface Survives {
        boolean canSurvive(IBlockState state, World level, BlockPos pos);
    }

    public static BlockPos.MutableBlockPos mutable(BlockPos pos) {
        return new BlockPos.MutableBlockPos(pos);
    }

    public static BlockPos.MutableBlockPos setWithOffset(BlockPos.MutableBlockPos cursor, BlockPos pos, EnumFacing direction) {
        return cursor.setPos(pos.getX() + direction.getXOffset(), pos.getY() + direction.getYOffset(), pos.getZ() + direction.getZOffset());
    }

    public static BlockPos.MutableBlockPos setWithOffset(BlockPos.MutableBlockPos cursor, BlockPos pos, int x, int y, int z) {
        return cursor.setPos(pos.getX() + x, pos.getY() + y, pos.getZ() + z);
    }

    /** The first position above the highest block that the type counts. */
    public static int getHeight(World level, Heightmap type, int x, int z) {
        return type.height(level, x, z);
    }

    public static Vec3d atCenterOf(BlockPos pos) {
        return new Vec3d(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D);
    }

    public static Vec3d atBottomCenterOf(BlockPos pos) {
        return new Vec3d(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D);
    }

    /** Whether a collision box stands between two points. */
    public static boolean isBlocked(World level, Vec3d from, Vec3d to) {
        return level.rayTraceBlocks(from, to, false, true, false) != null;
    }

    /** The state of the block that a block entity belongs to. */
    public static IBlockState stateOf(TileEntity tile) {
        return tile.getWorld().getBlockState(tile.getPos());
    }

    /** Whether the block of a block entity is still there: a client can still tick the block entity after a change of the block. */
    public static boolean isStillOn(TileEntity tile, Class<? extends Block> block) {
        return block.isInstance(stateOf(tile).getBlock());
    }

    /** The same state with the next value of a property. */
    public static IBlockState cycle(IBlockState state, IProperty<?> property) {
        return state.cycleProperty(property);
    }

    // ------------------------------------------------------------------ items

    /** The item of a block, of an item or of a holder of them. */
    public static Item asItem(Object thing) {
        if (thing instanceof java.util.function.Supplier<?> holder) {
            return asItem(holder.get());
        }
        return thing instanceof Block block ? blockItem(block) : thing instanceof ItemStack stack ? stack.getItem() : (Item) thing;
    }

    private static Item blockItem(Block block) {
        Item item = Item.getItemFromBlock(block);
        return item == net.minecraft.init.Items.AIR && block.getRegistryName() != null && ForgeRegistries.ITEMS.containsKey(block.getRegistryName())
                ? ForgeRegistries.ITEMS.getValue(block.getRegistryName()) : item;
    }


    public static boolean is(ItemStack stack, Item item) {
        return stack.getItem() == item;
    }

    public static boolean is(ItemStack stack, Tag<Item> tag) {
        return tag.contains(stack);
    }

    /** Players with infinite materials keep the item. */
    public static void consume(ItemStack stack, @Nullable EntityLivingBase entity) {
        if (!(entity instanceof EntityPlayer player) || !player.capabilities.isCreativeMode) {
            stack.shrink(1);
        }
    }

    /** A line of a tooltip. */
    public static String line(TextFormatting color, String key, Object... args) {
        return color + new TextComponentTranslation(key, args).getUnformattedText();
    }

    /** Drops a stack from the hands of a mob, as a present for someone. */
    public static void throwItem(EntityLivingBase thrower, ItemStack stack, Vec3d target) {
        if (stack.isEmpty() || thrower.world.isRemote) {
            return;
        }
        EntityItem item = new EntityItem(thrower.world, thrower.posX, thrower.posY + thrower.getEyeHeight() - 0.3D, thrower.posZ, stack);
        item.setThrower(thrower.getName());
        Vec3d way = target.subtract(thrower.getPositionVector()).normalize().scale(0.3D);
        setDeltaMovement(item, way);
        item.setDefaultPickupDelay();
        thrower.world.spawnEntity(item);
    }

    /** Whether one of the hands holds an item of the tag. */
    public static boolean isHolding(EntityLivingBase entity, Tag<Item> tag) {
        return tag.contains(entity.getHeldItemMainhand()) || tag.contains(entity.getHeldItemOffhand());
    }

    public static ItemStack copyWithCount(ItemStack stack, int count) {
        ItemStack copy = stack.copy();
        copy.setCount(count);
        return copy;
    }

    public static net.minecraft.nbt.NBTTagCompound getOrCreateTag(ItemStack stack) {
        if (!stack.hasTagCompound()) {
            stack.setTagCompound(new net.minecraft.nbt.NBTTagCompound());
        }
        return stack.getTagCompound();
    }

    /** A block or item of another mod, or null without that mod. */
    public static @Nullable Item optionalItem(String id) {
        ResourceLocation key = new ResourceLocation(id);
        return ForgeRegistries.ITEMS.containsKey(key) ? ForgeRegistries.ITEMS.getValue(key) : null;
    }

    // ------------------------------------------------------------------ entities

    @SuppressWarnings("unchecked")
    public static java.util.List<EntityPlayerMP> players(WorldServer level) {
        return (java.util.List<EntityPlayerMP>) (java.util.List<?>) level.playerEntities;
    }

    public static java.util.List<EntityPlayer> players(World level) {
        return level.playerEntities;
    }

    public static double getEyeY(Entity entity) {
        return entity.posY + entity.getEyeHeight();
    }

    /** The height at a share of the body. */
    public static double getY(Entity entity, double share) {
        return entity.posY + entity.height * share;
    }

    public static boolean isUnderWater(Entity entity) {
        return entity.isInWater() && isEyeInWater(entity);
    }

    public static boolean closerThan(Entity entity, Entity other, double distance) {
        return entity.getDistanceSq(other) < distance * distance;
    }

    public static boolean closerThan(Vec3d from, Vec3d to, double distance) {
        return from.squareDistanceTo(to) < distance * distance;
    }

    public static boolean closerThan(BlockPos from, BlockPos to, double distance) {
        return from.distanceSq(to) < distance * distance;
    }

    public static Vec3d multiply(Vec3d way, double x, double y, double z) {
        return new Vec3d(way.x * x, way.y * y, way.z * z);
    }

    /** Pushes the entity away from what hit it. */
    public static void knockback(EntityLivingBase entity, double strength, double x, double z) {
        entity.knockBack(null, (float) strength, x, z);
    }

    public static double lerp(double part, double from, double to) {
        return from + part * (to - from);
    }

    public static float lerp(float part, float from, float to) {
        return from + part * (to - from);
    }

    /** The turn from one angle to another by the shorter way. */
    public static float rotLerp(float part, float from, float to) {
        return from + part * MathHelper.wrapDegrees(to - from);
    }

    public static boolean is(Entity entity, Tag<Entity> tag) {
        return tag.contains(entity);
    }

    public static Vec3d getDeltaMovement(Entity entity) {
        return new Vec3d(entity.motionX, entity.motionY, entity.motionZ);
    }

    public static void setDeltaMovement(Entity entity, Vec3d motion) {
        setDeltaMovement(entity, motion.x, motion.y, motion.z);
    }

    public static void setDeltaMovement(Entity entity, double x, double y, double z) {
        entity.motionX = x;
        entity.motionY = y;
        entity.motionZ = z;
    }

    public static Vec3d position(Entity entity) {
        return new Vec3d(entity.posX, entity.posY, entity.posZ);
    }

    public static BlockPos blockPosition(Entity entity) {
        return new BlockPos(entity.posX, entity.posY, entity.posZ);
    }

    public static float getBbHeight(Entity entity) {
        return entity.height;
    }

    public static float getBbWidth(Entity entity) {
        return entity.width;
    }

    public static boolean isOnGround(Entity entity) {
        return entity.onGround;
    }

    public static boolean isDeadOrDying(EntityLivingBase entity) {
        return entity.getHealth() <= 0.0F;
    }

    public static void push(Entity entity, double x, double y, double z) {
        entity.addVelocity(x, y, z);
    }

    public static double distanceToSqr(Entity entity, Entity other) {
        return entity.getDistanceSq(other);
    }

    public static double distanceToSqr(Entity entity, double x, double y, double z) {
        return entity.getDistanceSq(x, y, z);
    }

    public static double distanceToSqr(Entity entity, Vec3d pos) {
        return entity.getDistanceSq(pos.x, pos.y, pos.z);
    }

    public static double distanceToSqr(Vec3d from, Vec3d to) {
        return from.squareDistanceTo(to);
    }

    public static Random getRandom(World level) {
        return level.rand;
    }

    public static Random getRandom(EntityLivingBase entity) {
        return entity.getRNG();
    }

    /** Whether the fluid of the block at the eyes is water. */
    public static boolean isEyeInWater(Entity entity) {
        return entity.isInsideOfMaterial(net.minecraft.block.material.Material.WATER);
    }

    public static AxisAlignedBB inflate(AxisAlignedBB box, double value) {
        return box.grow(value);
    }

    public static AxisAlignedBB inflate(AxisAlignedBB box, double x, double y, double z) {
        return box.grow(x, y, z);
    }

    public static AxisAlignedBB deflate(AxisAlignedBB box, double value) {
        return box.shrink(value);
    }

    /** Removes the goals that match. */
    public static void removeGoals(EntityAITasks tasks, java.util.function.Predicate<net.minecraft.entity.ai.EntityAIBase> predicate) {
        for (EntityAITasks.EntityAITaskEntry entry : new java.util.ArrayList<>(tasks.taskEntries)) {
            if (predicate.test(entry.action)) {
                tasks.removeTask(entry.action);
            }
        }
    }

    public static void hurtAndBreak(ItemStack stack, int amount, EntityPlayer player, EnumHand hand) {
        ItemStack copy = stack.copy();
        stack.damageItem(amount, player);
        if (stack.isEmpty()) {
            net.minecraftforge.event.ForgeEventFactory.onPlayerDestroyItem(player, copy, hand);
        }
    }

    /** Grants an advancement of the mod whose criterion is checked by code. */
    public static void grant(EntityPlayerMP player, ResourceLocation id) {
        Advancement advancement = player.getServerWorld().getAdvancementManager().getAdvancement(id);
        if (advancement != null) {
            player.getAdvancements().grantCriterion(advancement, "done");
        }
    }

    /** The depth of the fluid inside of the entity (0 without this fluid). */
    public static double getFluidHeight(Entity entity, Material fluid) {
        AxisAlignedBB box = entity.getEntityBoundingBox().shrink(0.001D);
        double top = 0.0D;
        for (BlockPos pos : BlockPos.getAllInBoxMutable(new BlockPos(box.minX, box.minY, box.minZ), new BlockPos(box.maxX, box.maxY, box.maxZ))) {
            IBlockState state = entity.world.getBlockState(pos);
            if (state.getMaterial() == fluid) {
                top = Math.max(top, BlockLiquid.getBlockLiquidHeight(state, entity.world, pos) + pos.getY());
            }
        }
        return Math.max(0.0D, top - box.minY);
    }

    // ------------------------------------------------------------------ particles

    /** On the client: one particle. */
    public static void addParticle(World level, ParticleType type, double x, double y, double z, double dx, double dy, double dz) {
        if (level.isRemote) {
            OneTwentyOneMod.proxy.spawnParticle(type, x, y, z, dx, dy, dz);
        }
    }

    public static void addAlwaysVisibleParticle(World level, ParticleType type, double x, double y, double z, double dx, double dy, double dz) {
        addParticle(level, type, x, y, z, dx, dy, dz);
    }

    /** On the server: shown to the players around. */
    public static void sendParticles(World level, ParticleType type, double x, double y, double z, int count, double dx, double dy, double dz,
                                     double speed) {
        if (level instanceof WorldServer server) {
            if (type.vanilla != null) {
                server.spawnParticle(type.vanilla, x, y, z, count, dx, dy, dz, speed, type.intArgs());
            } else {
                ModNetwork.sendParticles(server, type, x, y, z, count, dx, dy, dz, speed);
            }
        }
    }
}
