package fr.frostbreker.onetwentyone.item;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import fr.frostbreker.onetwentyone.init.ModEnchantments;
import fr.frostbreker.onetwentyone.init.ModItems;
import fr.frostbreker.onetwentyone.init.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Vanishable;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * Minecraft 1.21 Mace: heavy weapon whose Smash Attack scales with fall distance,
 * resets fall damage on hit, and supports Density, Breach, and Wind Burst enchantments.
 */
public class MaceItem extends Item implements Vanishable {
    private static final double BASE_ATTACK_DAMAGE = 5.0;
    private static final double BASE_ATTACK_SPEED = -3.4;

    private final Multimap<Attribute, AttributeModifier> defaultModifiers;

    public MaceItem(Properties properties) {
        super(properties);
        ImmutableMultimap.Builder<Attribute, AttributeModifier> builder = ImmutableMultimap.builder();
        builder.put(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_UUID, "Weapon modifier", BASE_ATTACK_DAMAGE, AttributeModifier.Operation.ADDITION));
        builder.put(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_UUID, "Weapon modifier", BASE_ATTACK_SPEED, AttributeModifier.Operation.ADDITION));
        this.defaultModifiers = builder.build();
    }

    @Override
    public boolean canAttackBlock(BlockState state, Level level, BlockPos pos, Player player) {
        return !player.isCreative();
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        stack.hurtAndBreak(1, attacker, e -> e.broadcastBreakEvent(EquipmentSlot.MAINHAND));

        Level level = attacker.level;
        float fallDistance = attacker.fallDistance;

        // Breach enchantment: bonus armor-piercing damage
        int breachLevel = EnchantmentHelper.getItemEnchantmentLevel(ModEnchantments.BREACH.get(), stack);
        if (breachLevel > 0 && target.getArmorValue() > 0) {
            float pierceBonus = Math.min(target.getArmorValue() * 0.15F * breachLevel, 10.0F);
            target.hurt(DamageSource.MAGIC, pierceBonus);
        }

        // Smash attack when falling > 1.5 blocks and not flying with elytra
        if (fallDistance > 1.5F && !attacker.isFallFlying()) {
            float bonusDamage = calculateSmashDamage(fallDistance);

            int densityLevel = EnchantmentHelper.getItemEnchantmentLevel(ModEnchantments.DENSITY.get(), stack);
            if (densityLevel > 0) {
                bonusDamage += 0.5F * densityLevel * fallDistance;
            }

            if (attacker instanceof Player player) {
                target.hurt(DamageSource.playerAttack(player), bonusDamage);
            } else {
                target.hurt(DamageSource.mobAttack(attacker), bonusDamage);
            }

            // Reset fall distance so attacker takes no fall damage
            attacker.fallDistance = 0.0F;
            Vec3 vel = attacker.getDeltaMovement();
            attacker.setDeltaMovement(vel.x, Math.max(vel.y, 0.0), vel.z);

            // Area knockback around target
            AABB knockbackBox = target.getBoundingBox().inflate(3.5);
            List<LivingEntity> nearby = level.getEntitiesOfClass(LivingEntity.class, knockbackBox,
                    e -> e != attacker && e != target && e.isAlive());
            for (LivingEntity other : nearby) {
                Vec3 dir = other.position().subtract(target.position());
                double dist = Math.max(dir.length(), 0.25);
                Vec3 push = dir.normalize().scale(0.8 / dist);
                other.push(push.x, 0.4, push.z);
            }

            // Wind Burst enchantment: launch attacker upward for chained smash attacks
            int windBurstLevel = EnchantmentHelper.getItemEnchantmentLevel(ModEnchantments.WIND_BURST.get(), stack);
            if (windBurstLevel > 0) {
                double launchY = 0.65 + (windBurstLevel * 0.35);
                attacker.setDeltaMovement(vel.x, launchY, vel.z);
                attacker.hurtMarked = true;
            }

            // Smash audio & particles
            if (level instanceof ServerLevel serverLevel) {
                serverLevel.playSound(null, target.blockPosition(),
                        fallDistance > 5.0F ? ModSounds.MACE_SMASH_GROUND_HEAVY.get() : ModSounds.MACE_SMASH_GROUND.get(),
                        SoundSource.PLAYERS, 1.0F, 1.0F);
                serverLevel.sendParticles(ParticleTypes.EXPLOSION, target.getX(), target.getY() + 0.5, target.getZ(), 4, 0.5, 0.2, 0.5, 0.05);
            }
        }

        return true;
    }

    public static float calculateSmashDamage(float fallDistance) {
        if (fallDistance <= 3.0F) {
            return 4.0F * fallDistance;
        } else if (fallDistance <= 8.0F) {
            return 12.0F + 2.0F * (fallDistance - 3.0F);
        } else {
            return 22.0F + (fallDistance - 8.0F);
        }
    }

    @Override
    public int getEnchantmentValue() {
        return 15;
    }

    @Override
    public boolean isValidRepairItem(ItemStack toRepair, ItemStack repair) {
        return repair.is(ModItems.BREEZE_ROD.get()) || super.isValidRepairItem(toRepair, repair);
    }

    @Override
    public Multimap<Attribute, AttributeModifier> getDefaultAttributeModifiers(EquipmentSlot slot) {
        return slot == EquipmentSlot.MAINHAND ? this.defaultModifiers : super.getDefaultAttributeModifiers(slot);
    }
}
