package fr.frostbreker.onetwentyone.mounts.spear;

import fr.frostbreker.onetwentyone.advancement.Progress;
import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.mounts.MountsOfMayhem;
import fr.frostbreker.onetwentyone.network.ModNetwork;
import fr.frostbreker.onetwentyone.util.Later;
import it.unimi.dsi.fastutil.objects.Object2LongMap;
import it.unimi.dsi.fastutil.objects.Object2LongOpenHashMap;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.CreatureAttribute;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.boss.dragon.EnderDragonPartEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.projectile.DamagingProjectileEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.server.SEntityVelocityPacket;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.stats.Stats;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EntityDamageSource;
import net.minecraft.util.Hand;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RayTraceContext;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.fml.network.PacketDistributor;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.WeakHashMap;

/** The blows of a spear. All of this happens on the server. */
public final class SpearCombat {
    private static final float MIN_REACH = 2.0F;
    private static final float MAX_REACH = 4.5F;
    private static final float CREATIVE_REACH = 6.5F;
    private static final float MOB_FACTOR = 0.5F;
    private static final double MARGIN = 0.125D;
    private static final int CONTACT_COOLDOWN = 10;
    /** Who was hit by the present charge of each bearer, and when. */
    private static final Map<LivingEntity, Object2LongMap<Entity>> STABBED = new WeakHashMap<>();

    private SpearCombat() {
    }

    // ---- left click ----

    /** A spear strikes only once its bearer is rested. The server allows five ticks of delay. */
    public static boolean isTired(PlayerEntity player, int allowed) {
        return player.getAttackStrengthScale(allowed) < 1.0F;
    }

    public static void stab(ServerPlayerEntity player) {
        ItemStack stack = player.getMainHandItem();
        if (!(stack.getItem() instanceof SpearItem spear) || player.isSpectator() || !player.isAlive() || isTired(player, 5)) {
            return;
        }
        player.resetLastActionTime();
        stab(player, spear, stack);
        player.resetAttackStrengthTicker();
    }

    private static void stab(LivingEntity attacker, SpearItem spear, ItemStack stack) {
        float damage = (float) attacker.getAttributeValue(Attributes.ATTACK_DAMAGE);
        boolean hit = false;
        for (Entity target : targets(attacker)) {
            hit |= strike(attacker, stack, target, damage, false, true, true, false);
        }
        lunge(attacker, stack);
        if (hit) {
            play(null, attacker, spear.getHitSound());
        }
        play(attacker instanceof PlayerEntity player ? player : null, attacker, spear.getAttackSound());
        attacker.swing(Hand.MAIN_HAND, false);
    }

    private static void play(PlayerEntity heard, Entity at, SoundEvent sound) {
        at.level.playSound(heard, at.getX(), at.getY(), at.getZ(), sound, at.getSoundSource(), 1.0F, 1.0F);
    }

    private static void lunge(LivingEntity attacker, ItemStack stack) {
        int level = EnchantmentHelper.getItemEnchantmentLevel(MountsOfMayhem.LUNGE.get(), stack);
        if (level <= 0 || attacker.isPassenger() || attacker.isFallFlying() || attacker.isInWater()
                || attacker instanceof PlayerEntity player && player.getFoodData().getFoodLevel() <= 6 && !player.abilities.mayfly) {
            return;
        }
        stack.hurtAndBreak(1, attacker, wearer -> wearer.broadcastBreakEvent(Hand.MAIN_HAND));
        if (attacker instanceof PlayerEntity player) {
            player.causeFoodExhaustion(4.0F * level);
        }
        Vector3d look = attacker.getLookAngle();
        attacker.push(look.x * 0.458D * level, 0.0D, look.z * 0.458D * level);
        attacker.hurtMarked = true;
        play(null, attacker, (level == 1 ? ModSounds.SPEAR_LUNGE_1 : level == 2 ? ModSounds.SPEAR_LUNGE_2 : ModSounds.SPEAR_LUNGE_3).get());
    }

    // ---- right click ----

    public static void charge(SpearItem spear, ItemStack stack, LivingEntity attacker, int elapsed) {
        if (elapsed == 0) {
            STABBED.put(attacker, new Object2LongOpenHashMap<>());
        }
        SpearItem.Charge charge = spear.getCharge();
        int time = elapsed - charge.delay();
        if (time < 0) {
            return;
        }
        Object2LongMap<Entity> stabbed = STABBED.computeIfAbsent(attacker, key -> new Object2LongOpenHashMap<>());
        long now = attacker.level.getGameTime();
        Vector3d look = attacker.getLookAngle();
        double speed = look.dot(MovingEntity.motion(attacker));
        double factor = attacker instanceof PlayerEntity ? 1.0D : 0.2D;
        double base = attacker.getAttributeBaseValue(Attributes.ATTACK_DAMAGE);
        boolean hit = false;
        for (Entity found : targets(attacker)) {
            Entity target = found instanceof EnderDragonPartEntity part ? part.parentMob : found;
            if (stabbed.containsKey(target) && now - stabbed.getLong(target) < CONTACT_COOLDOWN) {
                continue;
            }
            stabbed.put(target, now);
            double relative = Math.max(0.0D, speed - look.dot(MovingEntity.motion(target)));
            boolean dismount = charge.dismount().test(time, speed, factor);
            boolean knockback = charge.knockback().test(time, speed, factor);
            boolean damage = charge.damage().test(time, relative, factor);
            if (dismount || knockback || damage) {
                hit |= strike(attacker, stack, target, (float) base + MathHelper.floor(relative * charge.damageMultiplier()), true, damage, knockback, dismount);
            }
        }
        if (hit) {
            ModNetwork.CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> attacker), new SpearHitPacket(attacker.getId()));
            if (attacker instanceof ServerPlayerEntity player && stabbed.keySet().stream().filter(entity -> entity instanceof LivingEntity).count() >= 5) {
                Progress.grant(player, "adventure/spear_many_mobs");
            }
        }
    }

    // ---- both ----

    /** All that the point of the spear goes through, up to the first wall. */
    private static List<Entity> targets(LivingEntity attacker) {
        boolean creative = attacker instanceof PlayerEntity player && player.isCreative();
        double factor = attacker instanceof PlayerEntity ? 1.0D : MOB_FACTOR;
        Vector3d look = Vector3d.directionFromRotation(attacker.xRot, attacker.getYHeadRot());
        Vector3d eyes = attacker.getEyePosition(1.0F);
        Vector3d from = eyes.add(look.scale(MIN_REACH * factor));
        Vector3d to = eyes.add(look.scale((creative ? CREATIVE_REACH : MAX_REACH) * factor + Math.max(0.0D, MovingEntity.speed(attacker).dot(look))));
        RayTraceResult wall = attacker.level.clip(new RayTraceContext(eyes, to, RayTraceContext.BlockMode.COLLIDER, RayTraceContext.FluidMode.NONE, attacker));
        if (wall.getType() != RayTraceResult.Type.MISS) {
            to = wall.getLocation();
            if (eyes.distanceToSqr(to) < eyes.distanceToSqr(from)) {
                return Collections.emptyList();
            }
        }
        List<Entity> found = new ArrayList<>();
        for (Entity entity : attacker.level.getEntities(attacker, new AxisAlignedBB(from, to).inflate(1.0D), entity -> canHit(attacker, entity))) {
            AxisAlignedBB box = entity.getBoundingBox();
            if (box.contains(from) || box.clip(from, to).isPresent() || isGrazed(attacker, box, from, to)) {
                found.add(entity);
            }
        }
        return found;
    }

    /** A point that passes very near counts, unless a wall stands between it and the body. */
    private static boolean isGrazed(LivingEntity attacker, AxisAlignedBB box, Vector3d from, Vector3d to) {
        Optional<Vector3d> near = box.inflate(MARGIN).clip(from, to);
        if (!near.isPresent()) {
            return false;
        }
        RayTraceResult wall = attacker.level.clip(new RayTraceContext(near.get(), box.getCenter(), RayTraceContext.BlockMode.COLLIDER, RayTraceContext.FluidMode.NONE, attacker));
        return box.clip(near.get(), wall.getType() == RayTraceResult.Type.MISS ? box.getCenter() : wall.getLocation()).isPresent();
    }

    private static boolean canHit(Entity attacker, Entity target) {
        if (target.isInvulnerable() || !target.isAlive()) {
            return false;
        }
        return target.isPickable() && !attacker.isPassengerOfSameVehicle(target)
                && !(target instanceof PlayerEntity hurt && attacker instanceof PlayerEntity player && !player.canHarmPlayer(hurt));
    }

    private static boolean strike(LivingEntity attacker, ItemStack stack, Entity target, float damage, boolean charging, boolean hurts, boolean pushes, boolean dismounts) {
        PlayerEntity player = attacker instanceof PlayerEntity ? (PlayerEntity) attacker : null;
        if (player != null && (!ForgeHooks.onPlayerAttackTarget(player, target) || !target.isAttackable() || target.skipAttackInteraction(player))) {
            return false;
        }
        DamageSource source = new EntityDamageSource("spear", attacker);
        float bonus = EnchantmentHelper.getDamageBonus(stack, target instanceof LivingEntity living ? living.getMobType() : CreatureAttribute.UNDEFINED);
        if (player != null && !charging) {
            float rested = player.getAttackStrengthScale(0.5F);
            bonus *= rested;
            damage *= 0.2F + rested * rested * 0.8F;
        }
        if (player != null && pushes && target instanceof DamagingProjectileEntity) {
            target.hurt(source, damage);
            play(null, attacker, SoundEvents.PLAYER_ATTACK_NODAMAGE);
            return true;
        }
        float health = target instanceof LivingEntity living ? living.getHealth() : 0.0F;
        Vector3d motion = target.getDeltaMovement();
        boolean hurt = hurts && target.hurt(source, damage + bonus);
        if (hurt) {
            // The wound itself does not push: only the next lines do.
            target.setDeltaMovement(motion);
        }
        if (pushes) {
            push(attacker, target, 0.4F + ((float) attacker.getAttributeValue(Attributes.ATTACK_KNOCKBACK) + EnchantmentHelper.getItemEnchantmentLevel(
                    Enchantments.KNOCKBACK, stack)) / 2.0F);
        }
        boolean fallen = dismounts && target.isPassenger();
        if (fallen) {
            target.stopRiding();
        }
        if (!hurt && !pushes && !fallen) {
            return false;
        }
        if (hurt) {
            int fire = EnchantmentHelper.getItemEnchantmentLevel(Enchantments.FIRE_ASPECT, stack);
            if (fire > 0) {
                target.setSecondsOnFire(fire * 4);
            }
            if (target instanceof LivingEntity living) {
                EnchantmentHelper.doPostHurtEffects(living, attacker);
            }
            EnchantmentHelper.doPostDamageEffects(attacker, target);
        }
        attacker.setLastHurtMob(target);
        if (player != null) {
            if (bonus > 0.0F) {
                player.magicCrit(target);
            }
            if (target instanceof LivingEntity living) {
                stack.hurtEnemy(living, player);
                float dealt = health - living.getHealth();
                player.awardStat(Stats.DAMAGE_DEALT, Math.round(dealt * 10.0F));
                if (dealt > 2.0F) {
                    ((ServerWorld) player.level).sendParticles(ParticleTypes.DAMAGE_INDICATOR, target.getX(), target.getY(0.5D), target.getZ(), (int) (dealt * 0.5D), 0.1D, 0.0D, 0.1D, 0.2D);
                }
            }
            player.causeFoodExhaustion(0.1F);
        } else if (target instanceof LivingEntity living) {
            stack.getItem().hurtEnemy(stack, living, attacker);
        }
        return true;
    }

    private static void push(LivingEntity attacker, Entity target, float power) {
        float sin = MathHelper.sin(attacker.yRot * Later.DEG_TO_RAD);
        float cos = MathHelper.cos(attacker.yRot * Later.DEG_TO_RAD);
        if (target instanceof LivingEntity living) {
            living.knockback(power, sin, -cos);
        } else if (attacker instanceof PlayerEntity) {
            target.push(-sin * power, 0.1D, cos * power);
        }
        attacker.setDeltaMovement(attacker.getDeltaMovement().multiply(0.6D, 1.0D, 0.6D));
        if (attacker instanceof PlayerEntity player) {
            player.setSprinting(false);
        }
        if (target instanceof ServerPlayerEntity pushed) {
            pushed.connection.send(new SEntityVelocityPacket(pushed));
            pushed.hurtMarked = false;
        }
    }
}
