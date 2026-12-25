package fr.frostbreker.onetwentyone.item;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import fr.frostbreker.onetwentyone.common.compat.C;
import fr.frostbreker.onetwentyone.common.compat.ItemProps;
import fr.frostbreker.onetwentyone.common.item.ModItem;
import fr.frostbreker.onetwentyone.init.ModEnchantments;
import fr.frostbreker.onetwentyone.init.ModItems;
import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.trial.TrialEvents;
import fr.frostbreker.onetwentyone.util.Later;
import fr.frostbreker.onetwentyone.wind.WindBurst;
import fr.frostbreker.onetwentyone.wind.WindImpulse;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.item.EntityArmorStand;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Enchantments;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.server.SPacketEntityVelocity;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

/** The mace: the higher the fall, the harder the blow, and a blow that lands stops the fall. */
public class MaceItem extends ModItem {
    private static final double SMASH_RADIUS = 3.5D;
    private static final float SMASH_POWER = 0.7F;

    private static final ThreadLocal<Integer> ANVIL = ThreadLocal.withInitial(() -> 0);
    private final Multimap<String, AttributeModifier> modifiers;

    public MaceItem(ItemProps properties) {
        super(properties);
        this.modifiers = ImmutableMultimap.of(
                SharedMonsterAttributes.ATTACK_DAMAGE.getName(), new AttributeModifier(ATTACK_DAMAGE_MODIFIER, "Weapon modifier", 5.0D, 0),
                SharedMonsterAttributes.ATTACK_SPEED.getName(), new AttributeModifier(ATTACK_SPEED_MODIFIER, "Weapon modifier", -3.4D, 0));
    }

    public static boolean canSmash(EntityLivingBase attacker) {
        return attacker.fallDistance > 1.5F && !attacker.isElytraFlying();
    }

    /** What the fall adds to a blow, with Density. */
    public static float getSmashBonus(ItemStack stack, float fall) {
        float bonus = fall <= 3.0F ? 4.0F * fall : fall <= 8.0F ? 12.0F + 2.0F * (fall - 3.0F) : 14.0F + fall;
        return bonus + 0.5F * EnchantmentHelper.getEnchantmentLevel(ModEnchantments.DENSITY.get(), stack) * fall;
    }

    @Override
    public boolean canDestroyBlockInCreative(World level, BlockPos pos, ItemStack stack, EntityPlayer player) {
        return false;
    }

    @Override
    public boolean hitEntity(ItemStack stack, EntityLivingBase target, EntityLivingBase attacker) {
        boolean smash = canSmash(attacker);
        if (smash && attacker instanceof EntityPlayerMP player) {
            smash(player, target);
        }
        int burst = EnchantmentHelper.getEnchantmentLevel(ModEnchantments.WIND_BURST.get(), stack);
        if (smash && burst > 0 && attacker.world instanceof WorldServer level && !(attacker instanceof EntityPlayer player && player.capabilities.isFlying)) {
            float power = burst == 1 ? 1.2F : burst == 2 ? 1.75F : burst == 3 ? 2.2F : 1.5F + 0.35F * (burst - 1);
            WindBurst.explode(level, null, attacker.getPositionVector(), 3.5F, power, ModSounds.WIND_CHARGE_WIND_BURST.get());
        }
        stack.damageItem(1, attacker);
        if (smash) {
            attacker.fallDistance = 0.0F;
        }
        return true;
    }

    private static void smash(EntityPlayerMP player, EntityLivingBase target) {
        WorldServer level = player.getServerWorld();
        boolean heavy = player.fallDistance > 5.0F;
        WindImpulse.onSmash(player);
        C.setDeltaMovement(player, C.getDeltaMovement(player).x, 0.01D, C.getDeltaMovement(player).z);
        player.connection.sendPacket(new SPacketEntityVelocity(player));
        SoundEvent sound = !target.onGround ? ModSounds.MACE_SMASH_AIR.get() : heavy ? ModSounds.MACE_SMASH_GROUND_HEAVY.get() : ModSounds.MACE_SMASH_GROUND.get();
        level.playSound(null, player.posX, player.posY, player.posZ, sound, player.getSoundCategory(), 1.0F, 1.0F);
        TrialEvents.send(level, TrialEvents.SMASH_ATTACK, Later.onPos(target), 750);
        for (EntityLivingBase other : level.getEntitiesWithinAABB(EntityLivingBase.class, target.getEntityBoundingBox().grow(SMASH_RADIUS), entity -> isThrownBack(player, target, entity))) {
            Vec3d way = other.getPositionVector().subtract(target.getPositionVector());
            double power = (SMASH_RADIUS - way.length()) * SMASH_POWER * (heavy ? 2 : 1) * (1.0D - other.getEntityAttribute(SharedMonsterAttributes.KNOCKBACK_RESISTANCE).getAttributeValue());
            if (power > 0.0D) {
                Vec3d push = way.normalize().scale(power);
                other.addVelocity(push.x, SMASH_POWER, push.z);
                if (other instanceof EntityPlayerMP thrown) {
                    thrown.connection.sendPacket(new SPacketEntityVelocity(thrown));
                }
            }
        }
    }

    private static boolean isThrownBack(EntityPlayer player, Entity target, EntityLivingBase entity) {
        return !(entity instanceof EntityPlayer other && other.isSpectator()) && entity != player && entity != target && !player.isOnSameTeam(entity)
                && !(entity instanceof EntityTameable pet && pet.isTamed() && player.getUniqueID().equals(pet.getOwnerId()))
                && !(entity instanceof EntityArmorStand stand && stand.hasMarker())
                && target.getDistanceSq(entity) <= SMASH_RADIUS * SMASH_RADIUS;
    }

    @Override
    public int getItemEnchantability() {
        return 15;
    }

    /** An anvil can put Smite and Bane of Arthropods on a mace, a table cannot. The anvil asks once for each enchantment, right after its event. */
    static void allowOnAnvil(ItemStack addition) {
        int asked = 0;
        for (Enchantment enchantment : EnchantmentHelper.getEnchantments(addition).keySet()) {
            asked += isForAnvil(enchantment) ? 1 : 0;
        }
        ANVIL.set(asked);
    }

    private static boolean isForAnvil(Enchantment enchantment) {
        return enchantment == Enchantments.SMITE || enchantment == Enchantments.BANE_OF_ARTHROPODS;
    }

    @Override
    public boolean canApplyAtEnchantingTable(ItemStack stack, Enchantment enchantment) {
        if (isForAnvil(enchantment) && ANVIL.get() > 0) {
            ANVIL.set(ANVIL.get() - 1);
            return true;
        }
        return super.canApplyAtEnchantingTable(stack, enchantment) || enchantment == Enchantments.FIRE_ASPECT;
    }

    @Override
    public boolean getIsRepairable(ItemStack stack, ItemStack repair) {
        return Later.is(repair, ModItems.BREEZE_ROD.get());
    }

    @Override
    public Multimap<String, AttributeModifier> getAttributeModifiers(EntityEquipmentSlot slot, ItemStack stack) {
        return slot == EntityEquipmentSlot.MAINHAND ? this.modifiers : super.getAttributeModifiers(slot, stack);
    }
}
