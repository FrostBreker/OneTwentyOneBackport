package fr.frostbreker.onetwentyone.mounts.spear;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.advancement.Progress;
import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.mounts.MountsOfMayhem;
import fr.frostbreker.onetwentyone.network.ModNetwork;
import it.unimi.dsi.fastutil.objects.Object2LongMap;
import it.unimi.dsi.fastutil.objects.Object2LongOpenHashMap;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Interaction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.boss.EnderDragonPart;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractHurtingProjectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.WeakHashMap;

/** The blows of a spear. All of this happens on the server. */
public final class SpearCombat {
    public static final ResourceKey<DamageType> DAMAGE = ResourceKey.create(Registries.DAMAGE_TYPE, OneTwentyOneMod.id("spear"));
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
    public static boolean isTired(Player player, int allowed) {
        return player.getAttackStrengthScale(allowed) < 1.0F;
    }

    public static void stab(ServerPlayer player) {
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
        play(attacker instanceof Player player ? player : null, attacker, spear.getAttackSound());
        attacker.swing(InteractionHand.MAIN_HAND, false);
    }

    private static void play(Player heard, Entity at, SoundEvent sound) {
        at.level().playSound(heard, at.getX(), at.getY(), at.getZ(), sound, at.getSoundSource(), 1.0F, 1.0F);
    }

    private static void lunge(LivingEntity attacker, ItemStack stack) {
        int level = EnchantmentHelper.getItemEnchantmentLevel(MountsOfMayhem.LUNGE.get(), stack);
        if (level <= 0 || attacker.isPassenger() || attacker.isFallFlying() || attacker.isInWater()
                || attacker instanceof Player player && player.getFoodData().getFoodLevel() <= 6 && !player.getAbilities().mayfly) {
            return;
        }
        stack.hurtAndBreak(1, attacker, wearer -> wearer.broadcastBreakEvent(InteractionHand.MAIN_HAND));
        if (attacker instanceof Player player) {
            player.causeFoodExhaustion(4.0F * level);
        }
        Vec3 look = attacker.getLookAngle();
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
        long now = attacker.level().getGameTime();
        Vec3 look = attacker.getLookAngle();
        double speed = look.dot(MovingEntity.motion(attacker));
        double factor = attacker instanceof Player ? 1.0D : 0.2D;
        double base = attacker.getAttributeBaseValue(Attributes.ATTACK_DAMAGE);
        boolean hit = false;
        for (Entity found : targets(attacker)) {
            Entity target = found instanceof EnderDragonPart part ? part.parentMob : found;
            if (stabbed.containsKey(target) && now - stabbed.getLong(target) < CONTACT_COOLDOWN) {
                continue;
            }
            stabbed.put(target, now);
            double relative = Math.max(0.0D, speed - look.dot(MovingEntity.motion(target)));
            boolean dismount = charge.dismount().test(time, speed, factor);
            boolean knockback = charge.knockback().test(time, speed, factor);
            boolean damage = charge.damage().test(time, relative, factor);
            if (dismount || knockback || damage) {
                hit |= strike(attacker, stack, target, (float) base + Mth.floor(relative * charge.damageMultiplier()), true, damage, knockback, dismount);
            }
        }
        if (hit) {
            ModNetwork.CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> attacker), new SpearHitPacket(attacker.getId()));
            if (attacker instanceof ServerPlayer player && stabbed.keySet().stream().filter(entity -> entity instanceof LivingEntity).count() >= 5) {
                Progress.grant(player, "adventure/spear_many_mobs");
            }
        }
    }

    // ---- both ----

    /** All that the point of the spear goes through, up to the first wall. */
    private static List<Entity> targets(LivingEntity attacker) {
        boolean creative = attacker instanceof Player player && player.isCreative();
        double factor = attacker instanceof Player ? 1.0D : MOB_FACTOR;
        Vec3 look = Vec3.directionFromRotation(attacker.getXRot(), attacker.getYHeadRot());
        Vec3 eyes = attacker.getEyePosition();
        Vec3 from = eyes.add(look.scale(MIN_REACH * factor));
        Vec3 to = eyes.add(look.scale((creative ? CREATIVE_REACH : MAX_REACH) * factor + Math.max(0.0D, MovingEntity.speed(attacker).dot(look))));
        HitResult wall = attacker.level().clip(new ClipContext(eyes, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, attacker));
        if (wall.getType() != HitResult.Type.MISS) {
            to = wall.getLocation();
            if (eyes.distanceToSqr(to) < eyes.distanceToSqr(from)) {
                return List.of();
            }
        }
        List<Entity> found = new ArrayList<>();
        for (Entity entity : attacker.level().getEntities(attacker, new AABB(from, to).inflate(1.0D), entity -> canHit(attacker, entity))) {
            AABB box = entity.getBoundingBox();
            if (box.contains(from) || box.clip(from, to).isPresent() || isGrazed(attacker, box, from, to)) {
                found.add(entity);
            }
        }
        return found;
    }

    /** A point that passes very near counts, unless a wall stands between it and the body. */
    private static boolean isGrazed(LivingEntity attacker, AABB box, Vec3 from, Vec3 to) {
        Optional<Vec3> near = box.inflate(MARGIN).clip(from, to);
        if (near.isEmpty()) {
            return false;
        }
        HitResult wall = attacker.level().clip(new ClipContext(near.get(), box.getCenter(), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, attacker));
        return box.clip(near.get(), wall.getType() == HitResult.Type.MISS ? box.getCenter() : wall.getLocation()).isPresent();
    }

    private static boolean canHit(Entity attacker, Entity target) {
        if (target.isInvulnerable() || !target.isAlive()) {
            return false;
        }
        if (target instanceof Interaction) {
            return true;
        }
        return target.canBeHitByProjectile() && !attacker.isPassengerOfSameVehicle(target)
                && !(target instanceof Player hurt && attacker instanceof Player player && !player.canHarmPlayer(hurt));
    }

    private static boolean strike(LivingEntity attacker, ItemStack stack, Entity target, float damage, boolean charging, boolean hurts, boolean pushes, boolean dismounts) {
        Player player = attacker instanceof Player ? (Player) attacker : null;
        if (player != null && (!ForgeHooks.onPlayerAttackTarget(player, target) || !target.isAttackable() || target.skipAttackInteraction(player))) {
            return false;
        }
        DamageSource source = new DamageSource(attacker.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(DAMAGE), attacker);
        float bonus = EnchantmentHelper.getDamageBonus(stack, target instanceof LivingEntity living ? living.getMobType() : MobType.UNDEFINED);
        if (player != null && !charging) {
            float rested = player.getAttackStrengthScale(0.5F);
            bonus *= rested;
            damage *= 0.2F + rested * rested * 0.8F;
        }
        if (player != null && pushes && target instanceof AbstractHurtingProjectile) {
            target.hurt(source, damage);
            play(null, attacker, SoundEvents.PLAYER_ATTACK_NODAMAGE);
            return true;
        }
        float health = target instanceof LivingEntity living ? living.getHealth() : 0.0F;
        Vec3 motion = target.getDeltaMovement();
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
                    ((ServerLevel) player.level()).sendParticles(ParticleTypes.DAMAGE_INDICATOR, target.getX(), target.getY(0.5D), target.getZ(), (int) (dealt * 0.5D), 0.1D, 0.0D, 0.1D, 0.2D);
                }
            }
            player.causeFoodExhaustion(0.1F);
        } else if (target instanceof LivingEntity living) {
            stack.getItem().hurtEnemy(stack, living, attacker);
        }
        return true;
    }

    private static void push(LivingEntity attacker, Entity target, float power) {
        float sin = Mth.sin(attacker.getYRot() * Mth.DEG_TO_RAD);
        float cos = Mth.cos(attacker.getYRot() * Mth.DEG_TO_RAD);
        if (target instanceof LivingEntity living) {
            living.knockback(power, sin, -cos);
        } else if (attacker instanceof Player) {
            target.push(-sin * power, 0.1D, cos * power);
        }
        attacker.setDeltaMovement(attacker.getDeltaMovement().multiply(0.6D, 1.0D, 0.6D));
        if (attacker instanceof Player player) {
            player.setSprinting(false);
        }
        if (target instanceof ServerPlayer pushed) {
            pushed.connection.send(new ClientboundSetEntityMotionPacket(pushed));
            pushed.hurtMarked = false;
        }
    }
}
