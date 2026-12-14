package fr.frostbreker.onetwentyone.item;

import com.google.common.collect.Multimap;
import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.init.ModEnchantments;
import fr.frostbreker.onetwentyone.init.ModItems;
import fr.frostbreker.onetwentyone.init.ModSounds;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import java.util.List;

public class ItemMace extends Item {
    public ItemMace() {
        this.setRegistryName(OneTwentyOneMod.id("mace"));
        this.setTranslationKey(OneTwentyOneMod.MOD_ID + ".mace");
        this.setCreativeTab(OneTwentyOneMod.TAB);
        this.setMaxStackSize(1);
        this.setMaxDamage(500);
    }

    @Override
    public EnumRarity getRarity(ItemStack stack) { return EnumRarity.EPIC; }

    @Override
    public int getItemEnchantability() { return 15; }

    @Override
    public boolean getIsRepairable(ItemStack toRepair, ItemStack repair) {
        return repair.getItem() == ModItems.BREEZE_ROD || super.getIsRepairable(toRepair, repair);
    }

    @Override
    public boolean hitEntity(ItemStack stack, EntityLivingBase target, EntityLivingBase attacker) {
        stack.damageItem(1, attacker);
        World world = attacker.world;
        float fallDistance = attacker.fallDistance;

        int breach = EnchantmentHelper.getEnchantmentLevel(ModEnchantments.BREACH, stack);
        if (breach > 0 && target.getTotalArmorValue() > 0) {
            target.attackEntityFrom(DamageSource.MAGIC, Math.min(target.getTotalArmorValue() * 0.15F * breach, 10.0F));
        }

        if (fallDistance > 1.5F && !attacker.isElytraFlying()) {
            float bonus = fallDistance <= 3.0F ? 4.0F * fallDistance : (fallDistance <= 8.0F ? 12.0F + 2.0F * (fallDistance - 3.0F) : 22.0F + (fallDistance - 8.0F));
            int density = EnchantmentHelper.getEnchantmentLevel(ModEnchantments.DENSITY, stack);
            if (density > 0) bonus += 0.5F * density * fallDistance;

            target.attackEntityFrom(attacker instanceof EntityPlayer ? DamageSource.causePlayerDamage((EntityPlayer) attacker) : DamageSource.causeMobDamage(attacker), bonus);
            attacker.fallDistance = 0.0F;
            if (attacker.motionY < 0) attacker.motionY = 0;

            List<EntityLivingBase> nearby = world.getEntitiesWithinAABB(EntityLivingBase.class,
                    target.getEntityBoundingBox().grow(3.5), e -> e != attacker && e != target && e.isEntityAlive());
            for (EntityLivingBase other : nearby) {
                Vec3d dir = new Vec3d(other.posX - target.posX, other.posY - target.posY, other.posZ - target.posZ);
                double dist = Math.max(dir.length(), 0.25);
                Vec3d push = dir.normalize().scale(0.8 / dist);
                other.addVelocity(push.x, 0.4, push.z);
            }

            int windBurst = EnchantmentHelper.getEnchantmentLevel(ModEnchantments.WIND_BURST, stack);
            if (windBurst > 0) {
                attacker.motionY = 0.65 + (windBurst * 0.35);
                attacker.velocityChanged = true;
            }

            if (world instanceof WorldServer) {
                WorldServer ws = (WorldServer) world;
                ws.playSound(null, target.getPosition(), fallDistance > 5.0F ? ModSounds.MACE_SMASH_GROUND_HEAVY : ModSounds.MACE_SMASH_GROUND, SoundCategory.PLAYERS, 1.0F, 1.0F);
                ws.spawnParticle(EnumParticleTypes.EXPLOSION_NORMAL, target.posX, target.posY + 0.5, target.posZ, 6, 0.5, 0.2, 0.5, 0.05);
            }
        }
        return true;
    }

    @Override
    public Multimap<String, AttributeModifier> getItemAttributeModifiers(EntityEquipmentSlot slot) {
        Multimap<String, AttributeModifier> map = super.getItemAttributeModifiers(slot);
        if (slot == EntityEquipmentSlot.MAINHAND) {
            map.put(SharedMonsterAttributes.ATTACK_DAMAGE.getName(), new AttributeModifier(ATTACK_DAMAGE_MODIFIER, "Weapon modifier", 5.0, 0));
            map.put(SharedMonsterAttributes.ATTACK_SPEED.getName(), new AttributeModifier(ATTACK_SPEED_MODIFIER, "Weapon modifier", -3.4, 0));
        }
        return map;
    }
}
