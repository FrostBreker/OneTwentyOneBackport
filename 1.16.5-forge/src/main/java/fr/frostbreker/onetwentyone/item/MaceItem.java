package fr.frostbreker.onetwentyone.item;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import fr.frostbreker.onetwentyone.init.ModEnchantments;
import fr.frostbreker.onetwentyone.init.ModItems;
import fr.frostbreker.onetwentyone.init.ModSounds;
import net.minecraft.block.BlockState;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.IVanishable;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.attributes.Attribute;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

import java.util.List;

public class MaceItem extends Item implements IVanishable {
    private final Multimap<Attribute, AttributeModifier> defaultModifiers;

    public MaceItem(Properties properties) {
        super(properties);
        ImmutableMultimap.Builder<Attribute, AttributeModifier> builder = ImmutableMultimap.builder();
        builder.put(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_UUID, "Weapon modifier", 5.0, AttributeModifier.Operation.ADDITION));
        builder.put(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_UUID, "Weapon modifier", -3.4, AttributeModifier.Operation.ADDITION));
        this.defaultModifiers = builder.build();
    }

    @Override
    public boolean canAttackBlock(BlockState state, World level, BlockPos pos, PlayerEntity player) {
        return !player.isCreative();
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        stack.hurtAndBreak(1, attacker, e -> e.broadcastBreakEvent(EquipmentSlotType.MAINHAND));
        World level = attacker.level;
        float fallDistance = attacker.fallDistance;

        int breachLevel = EnchantmentHelper.getItemEnchantmentLevel(ModEnchantments.BREACH.get(), stack);
        if (breachLevel > 0 && target.getArmorValue() > 0) {
            float pierceBonus = Math.min(target.getArmorValue() * 0.15F * breachLevel, 10.0F);
            target.hurt(DamageSource.MAGIC, pierceBonus);
        }

        if (fallDistance > 1.5F && !attacker.isFallFlying()) {
            float bonusDamage = calculateSmashDamage(fallDistance);
            int densityLevel = EnchantmentHelper.getItemEnchantmentLevel(ModEnchantments.DENSITY.get(), stack);
            if (densityLevel > 0) bonusDamage += 0.5F * densityLevel * fallDistance;

            if (attacker instanceof PlayerEntity) {
                target.hurt(DamageSource.playerAttack((PlayerEntity) attacker), bonusDamage);
            } else {
                target.hurt(DamageSource.mobAttack(attacker), bonusDamage);
            }

            attacker.fallDistance = 0.0F;
            Vector3d vel = attacker.getDeltaMovement();
            attacker.setDeltaMovement(vel.x, Math.max(vel.y, 0.0), vel.z);

            AxisAlignedBB box = target.getBoundingBox().inflate(3.5);
            List<LivingEntity> nearby = level.getEntitiesOfClass(LivingEntity.class, box,
                    e -> e != attacker && e != target && e.isAlive());
            for (LivingEntity other : nearby) {
                Vector3d dir = other.position().subtract(target.position());
                double dist = Math.max(dir.length(), 0.25);
                Vector3d push = dir.normalize().scale(0.8 / dist);
                other.push(push.x, 0.4, push.z);
            }

            int windBurstLevel = EnchantmentHelper.getItemEnchantmentLevel(ModEnchantments.WIND_BURST.get(), stack);
            if (windBurstLevel > 0) {
                attacker.setDeltaMovement(vel.x, 0.65 + (windBurstLevel * 0.35), vel.z);
                attacker.hurtMarked = true;
            }

            if (level instanceof ServerWorld) {
                ServerWorld sw = (ServerWorld) level;
                sw.playSound(null, target.blockPosition(),
                        fallDistance > 5.0F ? ModSounds.MACE_SMASH_GROUND_HEAVY.get() : ModSounds.MACE_SMASH_GROUND.get(),
                        SoundCategory.PLAYERS, 1.0F, 1.0F);
                sw.sendParticles(ParticleTypes.EXPLOSION, target.getX(), target.getY() + 0.5, target.getZ(), 4, 0.5, 0.2, 0.5, 0.05);
            }
        }
        return true;
    }

    public static float calculateSmashDamage(float fallDistance) {
        if (fallDistance <= 3.0F) return 4.0F * fallDistance;
        if (fallDistance <= 8.0F) return 12.0F + 2.0F * (fallDistance - 3.0F);
        return 22.0F + (fallDistance - 8.0F);
    }

    @Override
    public int getEnchantmentValue() {
        return 15;
    }

    @Override
    public boolean isValidRepairItem(ItemStack toRepair, ItemStack repair) {
        return repair.getItem() == ModItems.BREEZE_ROD.get() || super.isValidRepairItem(toRepair, repair);
    }

    @Override
    public Multimap<Attribute, AttributeModifier> getDefaultAttributeModifiers(EquipmentSlotType slot) {
        return slot == EquipmentSlotType.MAINHAND ? this.defaultModifiers : super.getDefaultAttributeModifiers(slot);
    }
}
