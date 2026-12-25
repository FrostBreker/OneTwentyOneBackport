package fr.frostbreker.onetwentyone.leash;

import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.EnumFacing;
import net.minecraft.dispenser.IBehaviorDispenseItem;
import net.minecraft.block.BlockDispenser;
import fr.frostbreker.onetwentyone.common.compat.C;
import fr.frostbreker.onetwentyone.common.item.ModSpawnEgg;
import fr.frostbreker.onetwentyone.compat.GameEvent;
import fr.frostbreker.onetwentyone.ghast.HappyGhast;
import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLeashKnot;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityBoat;
import net.minecraft.entity.passive.AbstractHorse;
import net.minecraft.entity.passive.EntityLlama;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemMonsterPlacer;
import net.minecraft.item.ItemNameTag;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.stream.Collectors;

/** The leashes of 1.21.6: longer, springy, between any two animals or boats, and cut with shears. */
public final class Leashes {
    private static final double AREA = 32.0D;
    private static final double SNAP = 12.0D;
    private static final double ELASTIC = 6.0D;
    private static final double GHAST_SNAP = 16.0D;
    private static final double GHAST_ELASTIC = 10.0D;
    private static final Vec3d ELASTICITY = new Vec3d(0.8D, 0.2D, 0.8D);
    private static final double STIFFNESS = 0.11D;
    private static final double TORSION = 10.0D;
    private static final double DAMPENING = 0.3D;
    /** The control flag of the tasks that walk. */
    private static final int WALK = 1;
    private static final Vec3d[] ONE_ROPE = {new Vec3d(0.0D, 0.5D, 0.5D)};
    private static final Vec3d[] ONE_HAND = {new Vec3d(0.0D, 0.5D, 0.0D)};
    private static final Vec3d[] FOUR_ROPES = {new Vec3d(-0.5D, 0.5D, 0.5D), new Vec3d(-0.5D, 0.5D, -0.5D), new Vec3d(0.5D, 0.5D, -0.5D), new Vec3d(0.5D, 0.5D, 0.5D)};
    /** The last two places of each player: the server does not know how fast a player moves. */
    private static final Map<EntityPlayer, Vec3d[]> STEPS = new WeakHashMap<>();

    private Leashes() {
    }

    // ---- who is tied to whom ----

    public static List<Tied> tiedTo(Entity holder) {
        return tiedTo(holder.world, holder.getEntityBoundingBox().getCenter(), holder);
    }

    private static List<Tied> tiedTo(World level, Vec3d center, Entity holder) {
        return level.getEntitiesWithinAABB(Entity.class, Later.box(center, AREA), entity -> entity instanceof EntityLiving || entity instanceof EntityBoat).stream()
                .map(Tied::of).filter(tied -> tied.getHolder() == holder).collect(Collectors.toList());
    }

    private static double distance(Entity entity, Entity holder) {
        return holder.getEntityBoundingBox().getCenter().distanceTo(entity.getEntityBoundingBox().getCenter());
    }

    private static double snapDistance(Entity entity) {
        return entity instanceof HappyGhast ? GHAST_SNAP : SNAP;
    }

    private static double elasticDistance(Entity entity) {
        return entity instanceof HappyGhast ? GHAST_ELASTIC : ELASTIC;
    }

    private static boolean canTie(Tied tied, Entity holder, EntityPlayer player) {
        return tied.entity() != holder && distance(tied.entity(), holder) <= snapDistance(tied.entity()) && tied.canBeTied(player);
    }

    /** The knot at this fence. A new one makes its sound. */
    static EntityLeashKnot knot(World level, BlockPos pos) {
        EntityLeashKnot knot = EntityLeashKnot.getKnotForPosition(level, pos);
        return knot == null ? EntityLeashKnot.createKnot(level, pos) : knot;
    }

    /** A knot goes away with its last leash. */
    public static void released(@Nullable Entity holder) {
        if (holder instanceof EntityLeashKnot && !holder.world.isRemote && holder.isEntityAlive() && tiedTo(holder).isEmpty()) {
            holder.setDead();
        }
    }

    // ---- clicks ----

    static EnumActionResult interact(Entity target, EntityPlayer player, EnumHand hand) {
        ItemStack stack = player.getHeldItem(hand);
        if (player.isSpectator() || target instanceof EntityLiving mob && (!mob.isEntityAlive() || stack.getItem() instanceof ItemNameTag || stack.getItem() instanceof ItemMonsterPlacer
                || stack.getItem() instanceof ModSpawnEgg)) {
            return EnumActionResult.PASS;
        }
        boolean client = player.world.isRemote;
        Tied tied = Tied.of(target);
        if (target instanceof EntityLeashKnot knot) {
            return clickKnot(knot, player, hand);
        }
        if (player.isSneaking() && target.isEntityAlive() && tied != null && tied.canBeTied(player)
                && !(target instanceof EntityLivingBase living && living.isChild()) && tieAll(player, target)) {
            if (!client) {
                GameEvent.post(target.world, player, GameEvent.MOB_INTERACT, target.getPosition());
                target.playSound(ModSounds.LEAD_TIED.get(), 1.0F, 1.0F);
            }
            return EnumActionResult.SUCCESS;
        }
        if (Later.is(stack, Items.SHEARS)) {
            if (cutAll(target, player) || !player.isSneaking() && target instanceof EntityLiving mob && EquipmentShearing.shear(mob, player)) {
                stack.damageItem(1, player);
                return EnumActionResult.SUCCESS;
            }
        }
        if (target.isEntityAlive() && tied != null) {
            Entity holder = tied.getHolder();
            if (holder == player) {
                if (!client) {
                    tied.untie(!player.capabilities.isCreativeMode);
                    GameEvent.post(target, GameEvent.MOB_INTERACT, player);
                    target.playSound(ModSounds.LEAD_UNTIED.get(), 1.0F, 1.0F);
                }
                return EnumActionResult.SUCCESS;
            }
            if (Later.is(stack, Items.LEAD) && !(holder instanceof EntityPlayer) && canTie(tied, player, player)) {
                if (!client) {
                    if (holder != null) {
                        tied.untie(true);
                    }
                    tied.tieTo(player);
                    GameEvent.post(target, GameEvent.MOB_INTERACT, player);
                    target.playSound(ModSounds.LEAD_TIED.get(), 1.0F, 1.0F);
                    stack.shrink(1);
                }
                return EnumActionResult.SUCCESS;
            }
        }
        return EnumActionResult.PASS;
    }

    /** Ties everything the player leads to another holder. */
    private static boolean tieAll(EntityPlayer player, Entity holder) {
        boolean done = false;
        for (Tied tied : tiedTo(player)) {
            if (canTie(tied, holder, player)) {
                if (!player.world.isRemote) {
                    tied.tieTo(holder);
                }
                done = true;
            }
        }
        return done;
    }

    private static EnumActionResult clickKnot(EntityLeashKnot knot, EntityPlayer player, EnumHand hand) {
        if (player.world.isRemote) {
            return EnumActionResult.SUCCESS;
        }
        if (Later.is(player.getHeldItem(hand), Items.SHEARS) && cutAll(knot, player)) {
            player.getHeldItem(hand).damageItem(1, player);
            return EnumActionResult.SUCCESS;
        }
        boolean done = tieAll(player, knot);
        if (!done && !player.isSneaking()) {
            for (Tied tied : tiedTo(knot)) {
                if (canTie(tied, player, player)) {
                    tied.tieTo(player);
                    done = true;
                }
            }
        }
        if (done) {
            GameEvent.post(knot, GameEvent.BLOCK_ATTACH, player);
            knot.playSound(ModSounds.LEAD_TIED.get(), 1.0F, 1.0F);
            return EnumActionResult.SUCCESS;
        }
        return EnumActionResult.SUCCESS;
    }

    /** A click on a fence with a leash in the hand. */
    public static EnumActionResult tieToFence(EntityPlayer player, World level, BlockPos pos) {
        EntityLeashKnot knot = null;
        boolean done = false;
        for (Tied tied : tiedTo(level, C.atCenterOf(pos), player)) {
            if (knot == null) {
                knot = knot(level, pos);
            }
            if (canTie(tied, knot, player)) {
                tied.tieTo(knot);
                done = true;
            }
        }
        if (done) {
            GameEvent.post(level, player, GameEvent.BLOCK_ATTACH, pos);
        } else {
            released(knot);
        }
        return done ? EnumActionResult.SUCCESS : EnumActionResult.PASS;
    }

    // ---- shears ----

    /** Cuts the leash of this entity and every leash tied to it. */
    public static boolean cutAll(Entity entity, @Nullable EntityPlayer player) {
        List<Tied> others = tiedTo(entity);
        Tied own = Tied.of(entity);
        boolean leashed = own != null && own.getHolder() != null;
        if (!leashed && others.isEmpty()) {
            return false;
        }
        if (!entity.world.isRemote) {
            if (leashed) {
                own.untie(true);
            }
            others.forEach(tied -> tied.untie(true));
            GameEvent.post(entity, GameEvent.SHEAR, player);
            entity.world.playSound(null, entity.getPosition(), ModSounds.SHEARS_SNIP.get(), player == null ? entity.getSoundCategory() : SoundCategory.PLAYERS, 1.0F, 1.0F);
        }
        return true;
    }

    /** Shears in a dispenser cut the leashes in front of it. */
    public static void setup() {
        IBehaviorDispenseItem usual = BlockDispenser.DISPENSE_BEHAVIOR_REGISTRY.getObject(Items.SHEARS);
        BlockDispenser.DISPENSE_BEHAVIOR_REGISTRY.putObject(Items.SHEARS, (IBehaviorDispenseItem) (source, stack) -> {
            World level = source.getWorld();
            BlockPos front = source.getBlockPos().offset(source.getBlockState().getValue(BlockDispenser.FACING));
            for (Entity entity : level.getEntitiesWithinAABB(Entity.class, new AxisAlignedBB(front))) {
                if (cutAll(entity, null)) {
                    if (stack.attemptDamageItem(1, level.rand, null)) {
                        stack.setCount(0);
                    }
                    level.playEvent(1000, source.getBlockPos(), 0);
                    EnumFacing way = source.getBlockState().getValue(BlockDispenser.FACING);
                    level.playEvent(2000, source.getBlockPos(), way.getXOffset() + 1 + (way.getZOffset() + 1) * 3);
                    return stack;
                }
            }
            return usual.dispense(source, stack);
        });
    }

    // ---- pull ----

    static void rememberStep(EntityPlayer player) {
        Vec3d[] steps = STEPS.computeIfAbsent(player, any -> new Vec3d[]{player.getPositionVector(), player.getPositionVector()});
        steps[0] = steps[1];
        steps[1] = player.getPositionVector();
    }

    private static Vec3d movement(Entity entity) {
        if (entity instanceof EntityLiving mob && mob.isAIDisabled()) {
            return Vec3d.ZERO;
        }
        if (entity instanceof EntityPlayer || entity.getControllingPassenger() instanceof EntityPlayer) {
            Vec3d[] steps = STEPS.get(entity instanceof EntityPlayer player ? player : (EntityPlayer) entity.getControllingPassenger());
            return steps == null ? Vec3d.ZERO : steps[1].subtract(steps[0]);
        }
        return C.getDeltaMovement(entity);
    }

    /** One tick of the leash of this entity, on the server. */
    public static void tick(Entity entity) {
        Tied tied = Tied.of(entity);
        Entity holder = tied.getHolder();
        if (holder == null || holder.world != entity.world) {
            return;
        }
        double distance = distance(entity, holder);
        if (entity instanceof EntityCreature mob) {
            mob.setHomePosAndDistance(holder.getPosition(), (int) elasticDistance(entity) - 1);
        }
        if (holder instanceof LeashHolder strong && LeashShapes.hasFourRopes(entity)) {
            strong.holdFourRopes();
        }
        if (distance > snapDistance(entity)) {
            ((WorldServer) entity.world).playSound(null, holder.posX, holder.posY, holder.posZ, ModSounds.LEAD_BREAK.get(), SoundCategory.NEUTRAL, 1.0F, 1.0F);
            tied.untie(true);
            if (entity instanceof EntityCreature mob) {
                mob.tasks.disableControlFlag(WALK);
            }
        } else if (distance > elasticDistance(entity) - holder.width - entity.width && pull(entity, tied, holder)) {
            if (C.getDeltaMovement(entity).y > -0.5D && entity.fallDistance > 1.0F) {
                entity.fallDistance = 1.0F;
            }
            if (entity instanceof HappyGhast ghast) {
                ghast.stopFlight();
            } else if (entity instanceof AbstractHorse horse) {
                horse.setEatingHaystack(false);
            }
        } else if (entity instanceof EntityCreature mob && !(entity instanceof HappyGhast ghast && !ghast.isChild())) {
            follow(mob, holder);
        }
        entity.rotationYaw = (float) (entity.rotationYaw - tied.getSpin());
        tied.setSpin(tied.getSpin() * friction(entity));
    }

    /** The mob walks to its holder until they are two blocks apart. */
    private static void follow(EntityCreature mob, Entity holder) {
        if (mob instanceof EntityTameable pet && pet.isSitting()) {
            return;
        }
        mob.tasks.enableControlFlag(WALK);
        double distance = mob.getDistance(holder);
        Vec3d way = holder.getPositionVector().subtract(mob.getPositionVector()).normalize().scale(Math.max(distance - 2.0D, 0.0D));
        mob.getNavigator().tryMoveToXYZ(mob.posX + way.x, mob.posY + way.y, mob.posZ + way.z, mob instanceof EntityLlama ? 2.0D : 1.0D);
    }

    private static double friction(Entity entity) {
        if (entity.onGround) {
            BlockPos below = new BlockPos(entity.posX, entity.getEntityBoundingBox().minY - 0.5000001D, entity.posZ);
            return entity.world.getBlockState(below).getBlock().slipperiness * 0.91F;
        }
        return entity.isInWater() || entity.isInLava() ? 0.8D : 0.91D;
    }

    private static boolean pull(Entity entity, Tied tied, Entity holder) {
        boolean four = holder instanceof LeashHolder && LeashShapes.hasFourRopes(entity);
        Vec3d[] ropes = four ? FOUR_ROPES : ONE_ROPE;
        Vec3d[] hands = four ? FOUR_ROPES : ONE_HAND;
        Vec3d movement = movement(entity);
        Vec3d force = Vec3d.ZERO;
        double torque = 0.0D;
        boolean pulled = false;
        for (int i = 0; i < ropes.length; i++) {
            Vec3d arm = corner(entity, ropes[i]);
            Vec3d way = holder.getPositionVector().add(corner(holder, hands[i])).subtract(entity.getPositionVector().add(arm));
            double stretch = way.length() - elasticDistance(entity);
            if (stretch >= 0.0D) {
                Vec3d rope = way.normalize().scale(stretch);
                torque += arm.z * rope.x - arm.x * rope.z;
                force = force.add(movement.dotProduct(rope) >= 0.0D ? rope.scale(DAMPENING) : rope);
                pulled = true;
            }
        }
        if (pulled) {
            double share = four ? 0.25D : 1.0D;
            tied.setSpin(tied.getSpin() + TORSION * torque * share);
            C.setDeltaMovement(entity, C.getDeltaMovement(entity).add(C.multiply(force.scale(share), ELASTICITY.x, ELASTICITY.y, ELASTICITY.z)).add(movement(holder).subtract(movement).scale(STIFFNESS)));
            entity.isAirBorne = true;
        }
        return pulled;
    }

    private static Vec3d corner(Entity entity, Vec3d share) {
        return C.multiply(share, entity.width, entity.height, entity.width).rotateYaw(-entity.rotationYaw * Later.DEG_TO_RAD);
    }
}
