package fr.frostbreker.onetwentyone.mounts.spear;

import fr.frostbreker.onetwentyone.advancement.Progress;
import fr.frostbreker.onetwentyone.common.compat.C;
import fr.frostbreker.onetwentyone.common.compat.ParticleTypes;
import fr.frostbreker.onetwentyone.common.compat.RayTraceContext;
import fr.frostbreker.onetwentyone.entity.AbstractWindCharge;
import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.mounts.MountsOfMayhem;
import fr.frostbreker.onetwentyone.network.ModNetwork;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.entity.MultiPartEntityPart;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.projectile.EntityFireball;
import net.minecraft.init.Enchantments;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.server.SPacketEntityVelocity;
import net.minecraft.stats.StatList;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EntityDamageSource;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraftforge.common.ForgeHooks;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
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
    private static final Map<EntityLivingBase, Map<Entity, Long>> STABBED = new WeakHashMap<>();

    private SpearCombat() {
    }

    // ---- left click ----

    /** A spear strikes only once its bearer is rested. The server allows five ticks of delay. */
    public static boolean isTired(EntityPlayer player, int allowed) {
        return player.getCooledAttackStrength(allowed) < 1.0F;
    }

    public static void stab(EntityPlayerMP player) {
        ItemStack stack = player.getHeldItemMainhand();
        if (!(stack.getItem() instanceof SpearItem spear) || player.isSpectator() || !player.isEntityAlive() || isTired(player, 5)) {
            return;
        }
        player.markPlayerActive();
        stab(player, spear, stack);
        player.resetCooldown();
    }

    private static void stab(EntityLivingBase attacker, SpearItem spear, ItemStack stack) {
        float damage = (float) attacker.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).getAttributeValue();
        boolean hit = false;
        for (Entity target : targets(attacker)) {
            hit |= strike(attacker, stack, target, damage, false, true, true, false);
        }
        lunge(attacker, stack);
        if (hit) {
            play(null, attacker, spear.getHitSound());
        }
        play(attacker instanceof EntityPlayer player ? player : null, attacker, spear.getAttackSound());
        attacker.swingArm(EnumHand.MAIN_HAND);
    }

    private static void play(EntityPlayer heard, Entity at, SoundEvent sound) {
        at.world.playSound(heard, at.posX, at.posY, at.posZ, sound, at.getSoundCategory(), 1.0F, 1.0F);
    }

    private static void lunge(EntityLivingBase attacker, ItemStack stack) {
        int level = EnchantmentHelper.getEnchantmentLevel(MountsOfMayhem.LUNGE.get(), stack);
        if (level <= 0 || attacker.isRiding() || attacker.isElytraFlying() || attacker.isInWater()
                || attacker instanceof EntityPlayer player && player.getFoodStats().getFoodLevel() <= 6 && !player.capabilities.allowFlying) {
            return;
        }
        stack.damageItem(1, attacker);
        if (attacker instanceof EntityPlayer player) {
            player.addExhaustion(4.0F * level);
        }
        Vec3d look = attacker.getLookVec();
        attacker.addVelocity(look.x * 0.458D * level, 0.0D, look.z * 0.458D * level);
        attacker.velocityChanged = true;
        play(null, attacker, (level == 1 ? ModSounds.SPEAR_LUNGE_1 : level == 2 ? ModSounds.SPEAR_LUNGE_2 : ModSounds.SPEAR_LUNGE_3).get());
    }

    // ---- right click ----

    public static void charge(SpearItem spear, ItemStack stack, EntityLivingBase attacker, int elapsed) {
        if (elapsed == 0) {
            STABBED.put(attacker, new HashMap<>());
        }
        SpearItem.Charge charge = spear.getCharge();
        int time = elapsed - charge.delay();
        if (time < 0) {
            return;
        }
        Map<Entity, Long> stabbed = STABBED.computeIfAbsent(attacker, key -> new HashMap<>());
        long now = attacker.world.getTotalWorldTime();
        Vec3d look = attacker.getLookVec();
        double speed = look.dotProduct(MovingEntity.motion(attacker));
        double factor = attacker instanceof EntityPlayer ? 1.0D : 0.2D;
        double base = attacker.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).getBaseValue();
        boolean hit = false;
        for (Entity found : targets(attacker)) {
            Entity target = found instanceof MultiPartEntityPart part ? (Entity) part.parent : found;
            if (stabbed.containsKey(target) && now - stabbed.get(target) < CONTACT_COOLDOWN) {
                continue;
            }
            stabbed.put(target, now);
            double relative = Math.max(0.0D, speed - look.dotProduct(MovingEntity.motion(target)));
            boolean dismount = charge.dismount().test(time, speed, factor);
            boolean knockback = charge.knockback().test(time, speed, factor);
            boolean damage = charge.damage().test(time, relative, factor);
            if (dismount || knockback || damage) {
                hit |= strike(attacker, stack, target, (float) base + MathHelper.floor(relative * charge.damageMultiplier()), true, damage, knockback, dismount);
            }
        }
        if (hit) {
            ModNetwork.sendToTrackingAndSelf(attacker, new SpearHitPacket(attacker.getEntityId()));
            if (attacker instanceof EntityPlayerMP player && stabbed.keySet().stream().filter(entity -> entity instanceof EntityLivingBase).count() >= 5) {
                Progress.grant(player, "adventure/spear_many_mobs");
            }
        }
    }

    // ---- both ----

    /** All that the point of the spear goes through, up to the first wall. */
    private static List<Entity> targets(EntityLivingBase attacker) {
        boolean creative = attacker instanceof EntityPlayer player && player.isCreative();
        double factor = attacker instanceof EntityPlayer ? 1.0D : MOB_FACTOR;
        Vec3d look = Vec3d.fromPitchYaw(attacker.rotationPitch, attacker.getRotationYawHead());
        Vec3d eyes = attacker.getPositionEyes(1.0F);
        Vec3d from = eyes.add(look.scale(MIN_REACH * factor));
        Vec3d to = eyes.add(look.scale((creative ? CREATIVE_REACH : MAX_REACH) * factor + Math.max(0.0D, MovingEntity.speed(attacker).dotProduct(look))));
        RayTraceResult wall = RayTraceContext.clip(attacker.world, new RayTraceContext(eyes, to, RayTraceContext.BlockMode.COLLIDER, RayTraceContext.FluidMode.NONE, attacker));
        if (wall != null && wall.typeOfHit != RayTraceResult.Type.MISS) {
            to = wall.hitVec;
            if (eyes.squareDistanceTo(to) < eyes.squareDistanceTo(from)) {
                return Collections.emptyList();
            }
        }
        List<Entity> found = new ArrayList<>();
        for (Entity entity : attacker.world.getEntitiesInAABBexcluding(attacker, new AxisAlignedBB(from, to).grow(1.0D), entity -> canHit(attacker, entity))) {
            AxisAlignedBB box = entity.getEntityBoundingBox();
            if (box.contains(from) || box.calculateIntercept(from, to) != null || isGrazed(attacker, box, from, to)) {
                found.add(entity);
            }
        }
        return found;
    }

    /** A point that passes very near counts, unless a wall stands between it and the body. */
    private static boolean isGrazed(EntityLivingBase attacker, AxisAlignedBB box, Vec3d from, Vec3d to) {
        RayTraceResult near = box.grow(MARGIN).calculateIntercept(from, to);
        if (near == null) {
            return false;
        }
        RayTraceResult wall = RayTraceContext.clip(attacker.world, new RayTraceContext(near.hitVec, box.getCenter(), RayTraceContext.BlockMode.COLLIDER, RayTraceContext.FluidMode.NONE, attacker));
        return box.calculateIntercept(near.hitVec, wall == null || wall.typeOfHit == RayTraceResult.Type.MISS ? box.getCenter() : wall.hitVec) != null;
    }

    private static boolean canHit(Entity attacker, Entity target) {
        if (target.getIsInvulnerable() || !target.isEntityAlive()) {
            return false;
        }
        return target.canBeCollidedWith() && !attacker.isRidingSameEntity(target)
                && !(target instanceof EntityPlayer hurt && attacker instanceof EntityPlayer player && !player.canAttackPlayer(hurt));
    }

    private static boolean strike(EntityLivingBase attacker, ItemStack stack, Entity target, float damage, boolean charging, boolean hurts, boolean pushes, boolean dismounts) {
        EntityPlayer player = attacker instanceof EntityPlayer ? (EntityPlayer) attacker : null;
        if (player != null && (!ForgeHooks.onPlayerAttackTarget(player, target) || !target.canBeAttackedWithItem() || target.hitByEntity(player))) {
            return false;
        }
        DamageSource source = new EntityDamageSource("spear", attacker);
        float bonus = EnchantmentHelper.getModifierForCreature(stack, target instanceof EntityLivingBase living ? living.getCreatureAttribute() : EnumCreatureAttribute.UNDEFINED);
        if (player != null && !charging) {
            float rested = player.getCooledAttackStrength(0.5F);
            bonus *= rested;
            damage *= 0.2F + rested * rested * 0.8F;
        }
        if (player != null && pushes && (target instanceof EntityFireball || target instanceof AbstractWindCharge)) {
            target.attackEntityFrom(source, damage);
            play(null, attacker, SoundEvents.ENTITY_PLAYER_ATTACK_NODAMAGE);
            return true;
        }
        float health = target instanceof EntityLivingBase living ? living.getHealth() : 0.0F;
        Vec3d motion = C.getDeltaMovement(target);
        boolean hurt = hurts && target.attackEntityFrom(source, damage + bonus);
        if (hurt) {
            // The wound itself does not push: only the next lines do.
            C.setDeltaMovement(target, motion);
        }
        if (pushes) {
            push(attacker, target, 0.4F + EnchantmentHelper.getEnchantmentLevel(
                    Enchantments.KNOCKBACK, stack) / 2.0F);
        }
        boolean fallen = dismounts && target.isRiding();
        if (fallen) {
            target.dismountRidingEntity();
        }
        if (!hurt && !pushes && !fallen) {
            return false;
        }
        if (hurt) {
            int fire = EnchantmentHelper.getEnchantmentLevel(Enchantments.FIRE_ASPECT, stack);
            if (fire > 0) {
                target.setFire(fire * 4);
            }
            if (target instanceof EntityLivingBase living) {
                EnchantmentHelper.applyThornEnchantments(living, attacker);
            }
            EnchantmentHelper.applyArthropodEnchantments(attacker, target);
        }
        attacker.setLastAttackedEntity(target);
        if (player != null) {
            if (bonus > 0.0F) {
                player.onEnchantmentCritical(target);
            }
            if (target instanceof EntityLivingBase living) {
                stack.hitEntity(living, player);
                float dealt = health - living.getHealth();
                player.addStat(StatList.DAMAGE_DEALT, Math.round(dealt * 10.0F));
                if (dealt > 2.0F) {
                    C.sendParticles(player.world, ParticleTypes.DAMAGE_INDICATOR, target.posX, C.getY(target, 0.5D), target.posZ, (int) (dealt * 0.5D), 0.1D, 0.0D, 0.1D, 0.2D);
                }
            }
            player.addExhaustion(0.1F);
        } else if (target instanceof EntityLivingBase living) {
            stack.getItem().hitEntity(stack, living, attacker);
        }
        return true;
    }

    private static void push(EntityLivingBase attacker, Entity target, float power) {
        float sin = MathHelper.sin(attacker.rotationYaw * Later.DEG_TO_RAD);
        float cos = MathHelper.cos(attacker.rotationYaw * Later.DEG_TO_RAD);
        if (target instanceof EntityLivingBase living) {
            C.knockback(living, power, sin, -cos);
        } else if (attacker instanceof EntityPlayer) {
            target.addVelocity(-sin * power, 0.1D, cos * power);
        }
        C.setDeltaMovement(attacker, C.multiply(C.getDeltaMovement(attacker), 0.6D, 1.0D, 0.6D));
        if (attacker instanceof EntityPlayer player) {
            player.setSprinting(false);
        }
        if (target instanceof EntityPlayerMP pushed) {
            pushed.connection.sendPacket(new SPacketEntityVelocity(pushed));
            pushed.velocityChanged = false;
        }
    }
}
