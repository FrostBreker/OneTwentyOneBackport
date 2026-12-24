package fr.frostbreker.onetwentyone.leash;

import fr.frostbreker.onetwentyone.ghast.HappyGhast;
import fr.frostbreker.onetwentyone.init.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.decoration.LeashFenceKnotEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.NameTagItem;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/** The leashes of 1.21.6: longer, springy, between any two animals or boats, and cut with shears. */
public final class Leashes {
    private static final double AREA = 32.0D;
    private static final double SNAP = 12.0D;
    private static final double ELASTIC = 6.0D;
    private static final double GHAST_SNAP = 16.0D;
    private static final double GHAST_ELASTIC = 10.0D;
    private static final Vec3 ELASTICITY = new Vec3(0.8D, 0.2D, 0.8D);
    private static final double STIFFNESS = 0.11D;
    private static final double TORSION = 10.0D;
    private static final double DAMPENING = 0.3D;
    private static final Vec3[] ONE_ROPE = {new Vec3(0.0D, 0.5D, 0.5D)};
    private static final Vec3[] ONE_HAND = {new Vec3(0.0D, 0.5D, 0.0D)};
    private static final Vec3[] FOUR_ROPES = {new Vec3(-0.5D, 0.5D, 0.5D), new Vec3(-0.5D, 0.5D, -0.5D), new Vec3(0.5D, 0.5D, -0.5D), new Vec3(0.5D, 0.5D, 0.5D)};
    /** The last two places of each player: the server does not know how fast a player moves. */
    private static final Map<Player, Vec3[]> STEPS = new WeakHashMap<>();

    private Leashes() {
    }

    // ---- who is tied to whom ----

    public static List<Tied> tiedTo(Entity holder) {
        return tiedTo(holder.level, holder.getBoundingBox().getCenter(), holder);
    }

    private static List<Tied> tiedTo(Level level, Vec3 center, Entity holder) {
        return level.getEntitiesOfClass(Entity.class, AABB.ofSize(center, AREA, AREA, AREA), entity -> entity instanceof Tied tied && tied.onetwentyone$getHolder() == holder)
                .stream().map(Tied.class::cast).toList();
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

    private static boolean canTie(Tied tied, Entity holder, Player player) {
        return tied != holder && distance((Entity) tied, holder) <= snapDistance((Entity) tied) && tied.onetwentyone$canBeTied(player);
    }

    /** A knot goes away with its last leash. */
    public static void released(@Nullable Entity holder) {
        if (holder instanceof LeashFenceKnotEntity && !holder.level.isClientSide && holder.isAlive() && tiedTo(holder).isEmpty()) {
            holder.discard();
        }
    }

    // ---- clicks ----

    static InteractionResult interact(Entity target, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isSpectator() || target instanceof Mob mob && (!mob.isAlive() || stack.getItem() instanceof NameTagItem || stack.getItem() instanceof SpawnEggItem)) {
            return InteractionResult.PASS;
        }
        boolean client = player.level.isClientSide;
        if (target instanceof LeashFenceKnotEntity knot) {
            return clickKnot(knot, player, hand);
        }
        if (player.isSecondaryUseActive() && target.isAlive() && target instanceof Tied tied && tied.onetwentyone$canBeTied(player)
                && !(target instanceof LivingEntity living && living.isBaby()) && tieAll(player, target)) {
            if (!client) {
                target.level.gameEvent(GameEvent.ENTITY_INTERACT, target.blockPosition(), GameEvent.Context.of(player));
                target.playSound(ModSounds.LEAD_TIED.get(), 1.0F, 1.0F);
            }
            return InteractionResult.sidedSuccess(client);
        }
        if (stack.is(Items.SHEARS)) {
            if (cutAll(target, player) || !player.isSecondaryUseActive() && target instanceof Mob mob && EquipmentShearing.shear(mob, player)) {
                stack.hurtAndBreak(1, player, user -> user.broadcastBreakEvent(hand));
                return InteractionResult.sidedSuccess(client);
            }
        }
        if (target.isAlive() && target instanceof Tied tied) {
            Entity holder = tied.onetwentyone$getHolder();
            if (holder == player) {
                if (!client) {
                    tied.onetwentyone$untie(!player.getAbilities().instabuild);
                    target.gameEvent(GameEvent.ENTITY_INTERACT, player);
                    target.playSound(ModSounds.LEAD_UNTIED.get(), 1.0F, 1.0F);
                }
                return InteractionResult.sidedSuccess(client);
            }
            if (stack.is(Items.LEAD) && !(holder instanceof Player) && canTie(tied, player, player)) {
                if (!client) {
                    if (holder != null) {
                        tied.onetwentyone$untie(true);
                    }
                    tied.onetwentyone$tieTo(player);
                    target.gameEvent(GameEvent.ENTITY_INTERACT, player);
                    target.playSound(ModSounds.LEAD_TIED.get(), 1.0F, 1.0F);
                    stack.shrink(1);
                }
                return InteractionResult.sidedSuccess(client);
            }
        }
        return InteractionResult.PASS;
    }

    /** Ties everything the player leads to another holder. */
    private static boolean tieAll(Player player, Entity holder) {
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

    private static InteractionResult clickKnot(LeashFenceKnotEntity knot, Player player, InteractionHand hand) {
        if (player.level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        if (player.getItemInHand(hand).is(Items.SHEARS) && cutAll(knot, player)) {
            player.getItemInHand(hand).hurtAndBreak(1, player, user -> user.broadcastBreakEvent(hand));
            return InteractionResult.SUCCESS;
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
            knot.gameEvent(GameEvent.BLOCK_ATTACH, player);
            knot.playSound(ModSounds.LEAD_TIED.get(), 1.0F, 1.0F);
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.CONSUME;
    }

    /** A click on a fence with a leash in the hand. */
    public static InteractionResult tieToFence(Player player, Level level, BlockPos pos) {
        LeashFenceKnotEntity knot = null;
        boolean done = false;
        for (Tied tied : tiedTo(level, Vec3.atCenterOf(pos), player)) {
            if (knot == null) {
                knot = LeashFenceKnotEntity.getOrCreateKnot(level, pos);
                knot.playPlacementSound();
            }
            if (canTie(tied, knot, player)) {
                tied.onetwentyone$tieTo(knot);
                done = true;
            }
        }
        if (done) {
            level.gameEvent(GameEvent.BLOCK_ATTACH, pos, GameEvent.Context.of(player));
        } else {
            released(knot);
        }
        return done ? InteractionResult.SUCCESS : InteractionResult.PASS;
    }

    // ---- shears ----

    /** Cuts the leash of this entity and every leash tied to it. */
    public static boolean cutAll(Entity entity, @Nullable Player player) {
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
            entity.gameEvent(GameEvent.SHEAR, player);
            entity.level.playSound(null, entity.blockPosition(), ModSounds.SHEARS_SNIP.get(), player == null ? entity.getSoundSource() : SoundSource.PLAYERS, 1.0F, 1.0F);
        }
        return true;
    }

    // ---- pull ----

    static void rememberStep(Player player) {
        Vec3[] steps = STEPS.computeIfAbsent(player, any -> new Vec3[]{player.position(), player.position()});
        steps[0] = steps[1];
        steps[1] = player.position();
    }

    private static Vec3 movement(Entity entity) {
        if (entity instanceof Mob mob && mob.isNoAi()) {
            return Vec3.ZERO;
        }
        if (entity instanceof Player || entity.getControllingPassenger() instanceof Player) {
            Vec3[] steps = STEPS.get(entity instanceof Player player ? player : (Player) entity.getControllingPassenger());
            return steps == null ? Vec3.ZERO : steps[1].subtract(steps[0]);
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
        if (entity instanceof PathfinderMob mob) {
            mob.restrictTo(holder.blockPosition(), (int) elasticDistance(entity) - 1);
        }
        if (holder instanceof LeashHolder strong && LeashShapes.hasFourRopes(entity)) {
            strong.holdFourRopes();
        }
        if (distance > snapDistance(entity)) {
            ((ServerLevel) entity.level).playSound(null, holder.getX(), holder.getY(), holder.getZ(), ModSounds.LEAD_BREAK.get(), SoundSource.NEUTRAL, 1.0F, 1.0F);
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
        entity.setYRot((float) (entity.getYRot() - tied.onetwentyone$getSpin()));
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
        Vec3[] ropes = four ? FOUR_ROPES : ONE_ROPE;
        Vec3[] hands = four ? FOUR_ROPES : ONE_HAND;
        Vec3 movement = movement(entity);
        Vec3 force = Vec3.ZERO;
        double torque = 0.0D;
        boolean pulled = false;
        for (int i = 0; i < ropes.length; i++) {
            Vec3 arm = corner(entity, ropes[i]);
            Vec3 way = holder.position().add(corner(holder, hands[i])).subtract(entity.position().add(arm));
            double stretch = way.length() - elasticDistance(entity);
            if (stretch >= 0.0D) {
                Vec3 rope = way.normalize().scale(stretch);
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

    private static Vec3 corner(Entity entity, Vec3 share) {
        return share.multiply(entity.getBbWidth(), entity.getBbHeight(), entity.getBbWidth()).yRot(-entity.getYRot() * Mth.DEG_TO_RAD);
    }
}
