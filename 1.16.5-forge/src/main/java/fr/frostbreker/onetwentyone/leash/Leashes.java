package fr.frostbreker.onetwentyone.leash;

import fr.frostbreker.onetwentyone.compat.GameEvent;
import fr.frostbreker.onetwentyone.ghast.HappyGhast;
import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.entity.CreatureEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.item.LeashKnotEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.NameTagItem;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.Hand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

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
    private static final Vector3d ELASTICITY = new Vector3d(0.8D, 0.2D, 0.8D);
    private static final double STIFFNESS = 0.11D;
    private static final double TORSION = 10.0D;
    private static final double DAMPENING = 0.3D;
    private static final Vector3d[] ONE_ROPE = {new Vector3d(0.0D, 0.5D, 0.5D)};
    private static final Vector3d[] ONE_HAND = {new Vector3d(0.0D, 0.5D, 0.0D)};
    private static final Vector3d[] FOUR_ROPES = {new Vector3d(-0.5D, 0.5D, 0.5D), new Vector3d(-0.5D, 0.5D, -0.5D), new Vector3d(0.5D, 0.5D, -0.5D), new Vector3d(0.5D, 0.5D, 0.5D)};
    /** The last two places of each player: the server does not know how fast a player moves. */
    private static final Map<PlayerEntity, Vector3d[]> STEPS = new WeakHashMap<>();

    private Leashes() {
    }

    // ---- who is tied to whom ----

    public static List<Tied> tiedTo(Entity holder) {
        return tiedTo(holder.level, holder.getBoundingBox().getCenter(), holder);
    }

    private static List<Tied> tiedTo(World level, Vector3d center, Entity holder) {
        return level.getEntitiesOfClass(Entity.class, Later.box(center, AREA), entity -> entity instanceof Tied tied && tied.onetwentyone$getHolder() == holder)
                .stream().map(Tied.class::cast).collect(Collectors.toList());
    }

    private static double distance(Entity entity, Entity holder) {
        return holder.getBoundingBox().getCenter().distanceTo(entity.getBoundingBox().getCenter());
    }

    private static double snapDistance(Entity entity) {
        return entity instanceof HappyGhast ? GHAST_SNAP : SNAP;
    }

    private static double elasticDistance(Entity entity) {
        return entity instanceof HappyGhast ? GHAST_ELASTIC : ELASTIC;
    }

    private static boolean canTie(Tied tied, Entity holder, PlayerEntity player) {
        return tied != holder && distance((Entity) tied, holder) <= snapDistance((Entity) tied) && tied.onetwentyone$canBeTied(player);
    }

    /** A knot goes away with its last leash. */
    public static void released(@Nullable Entity holder) {
        if (holder instanceof LeashKnotEntity && !holder.level.isClientSide && holder.isAlive() && tiedTo(holder).isEmpty()) {
            holder.remove();
        }
    }

    // ---- clicks ----

    static ActionResultType interact(Entity target, PlayerEntity player, Hand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isSpectator() || target instanceof MobEntity mob && (!mob.isAlive() || stack.getItem() instanceof NameTagItem || stack.getItem() instanceof SpawnEggItem)) {
            return ActionResultType.PASS;
        }
        boolean client = player.level.isClientSide;
        if (target instanceof LeashKnotEntity knot) {
            return clickKnot(knot, player, hand);
        }
        if (player.isSecondaryUseActive() && target.isAlive() && target instanceof Tied tied && tied.onetwentyone$canBeTied(player)
                && !(target instanceof LivingEntity living && living.isBaby()) && tieAll(player, target)) {
            if (!client) {
                GameEvent.post(target.level, player, GameEvent.MOB_INTERACT, target.blockPosition());
                target.playSound(ModSounds.LEAD_TIED.get(), 1.0F, 1.0F);
            }
            return ActionResultType.sidedSuccess(client);
        }
        if (Later.is(stack, Items.SHEARS)) {
            if (cutAll(target, player) || !player.isSecondaryUseActive() && target instanceof MobEntity mob && EquipmentShearing.shear(mob, player)) {
                stack.hurtAndBreak(1, player, user -> user.broadcastBreakEvent(hand));
                return ActionResultType.sidedSuccess(client);
            }
        }
        if (target.isAlive() && target instanceof Tied tied) {
            Entity holder = tied.onetwentyone$getHolder();
            if (holder == player) {
                if (!client) {
                    tied.onetwentyone$untie(!player.abilities.instabuild);
                    GameEvent.post(target, GameEvent.MOB_INTERACT, player);
                    target.playSound(ModSounds.LEAD_UNTIED.get(), 1.0F, 1.0F);
                }
                return ActionResultType.sidedSuccess(client);
            }
            if (Later.is(stack, Items.LEAD) && !(holder instanceof PlayerEntity) && canTie(tied, player, player)) {
                if (!client) {
                    if (holder != null) {
                        tied.onetwentyone$untie(true);
                    }
                    tied.onetwentyone$tieTo(player);
                    GameEvent.post(target, GameEvent.MOB_INTERACT, player);
                    target.playSound(ModSounds.LEAD_TIED.get(), 1.0F, 1.0F);
                    stack.shrink(1);
                }
                return ActionResultType.sidedSuccess(client);
            }
        }
        return ActionResultType.PASS;
    }

    /** Ties everything the player leads to another holder. */
    private static boolean tieAll(PlayerEntity player, Entity holder) {
        boolean done = false;
        for (Tied tied : tiedTo(player)) {
            if (canTie(tied, holder, player)) {
                if (!player.level.isClientSide) {
                    tied.onetwentyone$tieTo(holder);
                }
                done = true;
            }
        }
        return done;
    }

    private static ActionResultType clickKnot(LeashKnotEntity knot, PlayerEntity player, Hand hand) {
        if (player.level.isClientSide) {
            return ActionResultType.SUCCESS;
        }
        if (Later.is(player.getItemInHand(hand), Items.SHEARS) && cutAll(knot, player)) {
            player.getItemInHand(hand).hurtAndBreak(1, player, user -> user.broadcastBreakEvent(hand));
            return ActionResultType.SUCCESS;
        }
        boolean done = tieAll(player, knot);
        if (!done && !player.isSecondaryUseActive()) {
            for (Tied tied : tiedTo(knot)) {
                if (canTie(tied, player, player)) {
                    tied.onetwentyone$tieTo(player);
                    done = true;
                }
            }
        }
        if (done) {
            GameEvent.post(knot, GameEvent.BLOCK_ATTACH, player);
            knot.playSound(ModSounds.LEAD_TIED.get(), 1.0F, 1.0F);
            return ActionResultType.SUCCESS;
        }
        return ActionResultType.CONSUME;
    }

    /** A click on a fence with a leash in the hand. */
    public static ActionResultType tieToFence(PlayerEntity player, World level, BlockPos pos) {
        LeashKnotEntity knot = null;
        boolean done = false;
        for (Tied tied : tiedTo(level, Vector3d.atCenterOf(pos), player)) {
            if (knot == null) {
                knot = LeashKnotEntity.getOrCreateKnot(level, pos);
                knot.playPlacementSound();
            }
            if (canTie(tied, knot, player)) {
                tied.onetwentyone$tieTo(knot);
                done = true;
            }
        }
        if (done) {
            GameEvent.post(level, player, GameEvent.BLOCK_ATTACH, pos);
        } else {
            released(knot);
        }
        return done ? ActionResultType.SUCCESS : ActionResultType.PASS;
    }

    // ---- shears ----

    /** Cuts the leash of this entity and every leash tied to it. */
    public static boolean cutAll(Entity entity, @Nullable PlayerEntity player) {
        List<Tied> others = tiedTo(entity);
        boolean leashed = entity instanceof Tied tied && tied.onetwentyone$getHolder() != null;
        if (!leashed && others.isEmpty()) {
            return false;
        }
        if (!entity.level.isClientSide) {
            if (leashed) {
                ((Tied) entity).onetwentyone$untie(true);
            }
            others.forEach(tied -> tied.onetwentyone$untie(true));
            GameEvent.post(entity, GameEvent.SHEAR, player);
            entity.level.playSound(null, entity.blockPosition(), ModSounds.SHEARS_SNIP.get(), player == null ? entity.getSoundSource() : SoundCategory.PLAYERS, 1.0F, 1.0F);
        }
        return true;
    }

    // ---- pull ----

    static void rememberStep(PlayerEntity player) {
        Vector3d[] steps = STEPS.computeIfAbsent(player, any -> new Vector3d[]{player.position(), player.position()});
        steps[0] = steps[1];
        steps[1] = player.position();
    }

    private static Vector3d movement(Entity entity) {
        if (entity instanceof MobEntity mob && mob.isNoAi()) {
            return Vector3d.ZERO;
        }
        if (entity instanceof PlayerEntity || entity.getControllingPassenger() instanceof PlayerEntity) {
            Vector3d[] steps = STEPS.get(entity instanceof PlayerEntity player ? player : (PlayerEntity) entity.getControllingPassenger());
            return steps == null ? Vector3d.ZERO : steps[1].subtract(steps[0]);
        }
        return entity.getDeltaMovement();
    }

    /** One tick of the leash of this entity, on the server. */
    public static void tick(Entity entity) {
        Tied tied = (Tied) entity;
        Entity holder = tied.onetwentyone$getHolder();
        if (holder == null || holder.level != entity.level) {
            return;
        }
        double distance = distance(entity, holder);
        if (entity instanceof CreatureEntity mob) {
            mob.restrictTo(holder.blockPosition(), (int) elasticDistance(entity) - 1);
        }
        if (holder instanceof LeashHolder strong && LeashShapes.hasFourRopes(entity)) {
            strong.holdFourRopes();
        }
        if (distance > snapDistance(entity)) {
            ((ServerWorld) entity.level).playSound(null, holder.getX(), holder.getY(), holder.getZ(), ModSounds.LEAD_BREAK.get(), SoundCategory.NEUTRAL, 1.0F, 1.0F);
            tied.onetwentyone$untie(true);
            if (entity instanceof LeashWalker walker) {
                walker.onetwentyone$leashSnapped();
            }
        } else if (distance > elasticDistance(entity) - holder.getBbWidth() - entity.getBbWidth() && pull(entity, tied, holder)) {
            if (entity.getDeltaMovement().y > -0.5D && entity.fallDistance > 1.0F) {
                entity.fallDistance = 1.0F;
            }
            if (entity instanceof LeashWalker walker) {
                walker.onetwentyone$leashPulled();
            }
        } else if (entity instanceof LeashWalker walker) {
            walker.onetwentyone$followHolder(holder);
        }
        entity.yRot = (float) (entity.yRot - tied.onetwentyone$getSpin());
        tied.onetwentyone$setSpin(tied.onetwentyone$getSpin() * friction(entity));
    }

    private static double friction(Entity entity) {
        if (entity.isOnGround()) {
            BlockPos below = new BlockPos(entity.getX(), entity.getBoundingBox().minY - 0.5000001D, entity.getZ());
            return entity.level.getBlockState(below).getBlock().getFriction() * 0.91F;
        }
        return entity.isInWater() || entity.isInLava() ? 0.8D : 0.91D;
    }

    private static boolean pull(Entity entity, Tied tied, Entity holder) {
        boolean four = holder instanceof LeashHolder && LeashShapes.hasFourRopes(entity);
        Vector3d[] ropes = four ? FOUR_ROPES : ONE_ROPE;
        Vector3d[] hands = four ? FOUR_ROPES : ONE_HAND;
        Vector3d movement = movement(entity);
        Vector3d force = Vector3d.ZERO;
        double torque = 0.0D;
        boolean pulled = false;
        for (int i = 0; i < ropes.length; i++) {
            Vector3d arm = corner(entity, ropes[i]);
            Vector3d way = holder.position().add(corner(holder, hands[i])).subtract(entity.position().add(arm));
            double stretch = way.length() - elasticDistance(entity);
            if (stretch >= 0.0D) {
                Vector3d rope = way.normalize().scale(stretch);
                torque += arm.z * rope.x - arm.x * rope.z;
                force = force.add(movement.dot(rope) >= 0.0D ? rope.scale(DAMPENING) : rope);
                pulled = true;
            }
        }
        if (pulled) {
            double share = four ? 0.25D : 1.0D;
            tied.onetwentyone$setSpin(tied.onetwentyone$getSpin() + TORSION * torque * share);
            entity.setDeltaMovement(entity.getDeltaMovement().add(force.scale(share).multiply(ELASTICITY)).add(movement(holder).subtract(movement).scale(STIFFNESS)));
            entity.hasImpulse = true;
        }
        return pulled;
    }

    private static Vector3d corner(Entity entity, Vector3d share) {
        return share.multiply(entity.getBbWidth(), entity.getBbHeight(), entity.getBbWidth()).yRot(-entity.yRot * Later.DEG_TO_RAD);
    }
}
