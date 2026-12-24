package fr.frostbreker.onetwentyone.item;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import fr.frostbreker.onetwentyone.init.ModEnchantments;
import fr.frostbreker.onetwentyone.init.ModItems;
import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.trial.TrialEvents;
import fr.frostbreker.onetwentyone.util.Later;
import fr.frostbreker.onetwentyone.wind.WindBurst;
import fr.frostbreker.onetwentyone.wind.WindImpulse;
import net.minecraft.block.BlockState;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.enchantment.IVanishable;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.attributes.Attribute;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.item.ArmorStandEntity;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.server.SEntityVelocityPacket;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

/** The mace: the higher the fall, the harder the blow, and a blow that lands stops the fall. */
public class MaceItem extends Item implements IVanishable {
    private static final double SMASH_RADIUS = 3.5D;
    private static final float SMASH_POWER = 0.7F;

    private final Multimap<Attribute, AttributeModifier> modifiers;

    public MaceItem(Properties properties) {
        super(properties);
        this.modifiers = ImmutableMultimap.of(
                Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_UUID, "Weapon modifier", 5.0D, AttributeModifier.Operation.ADDITION),
                Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_UUID, "Weapon modifier", -3.4D, AttributeModifier.Operation.ADDITION));
    }

    public static boolean canSmash(LivingEntity attacker) {
        return attacker.fallDistance > 1.5F && !attacker.isFallFlying();
    }

    /** What the fall adds to a blow, with Density. */
    public static float getSmashBonus(ItemStack stack, float fall) {
        float bonus = fall <= 3.0F ? 4.0F * fall : fall <= 8.0F ? 12.0F + 2.0F * (fall - 3.0F) : 14.0F + fall;
        return bonus + 0.5F * EnchantmentHelper.getItemEnchantmentLevel(ModEnchantments.DENSITY.get(), stack) * fall;
    }

    @Override
    public boolean canAttackBlock(BlockState state, World level, BlockPos pos, PlayerEntity player) {
        return !player.isCreative();
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        boolean smash = canSmash(attacker);
        if (smash && attacker instanceof ServerPlayerEntity player) {
            smash(player, target);
        }
        int burst = EnchantmentHelper.getItemEnchantmentLevel(ModEnchantments.WIND_BURST.get(), stack);
        if (smash && burst > 0 && attacker.level instanceof ServerWorld level && !(attacker instanceof PlayerEntity player && player.abilities.flying)) {
            float power = burst == 1 ? 1.2F : burst == 2 ? 1.75F : burst == 3 ? 2.2F : 1.5F + 0.35F * (burst - 1);
            WindBurst.explode(level, null, attacker.position(), 3.5F, power, ModSounds.WIND_CHARGE_WIND_BURST.get());
        }
        stack.hurtAndBreak(1, attacker, wearer -> wearer.broadcastBreakEvent(EquipmentSlotType.MAINHAND));
        if (smash) {
            attacker.fallDistance = 0.0F;
        }
        return true;
    }

    private static void smash(ServerPlayerEntity player, LivingEntity target) {
        ServerWorld level = player.getLevel();
        boolean heavy = player.fallDistance > 5.0F;
        WindImpulse.onSmash(player);
        player.setDeltaMovement(player.getDeltaMovement().x, 0.01D, player.getDeltaMovement().z);
        player.connection.send(new SEntityVelocityPacket(player));
        SoundEvent sound = !target.isOnGround() ? ModSounds.MACE_SMASH_AIR.get() : heavy ? ModSounds.MACE_SMASH_GROUND_HEAVY.get() : ModSounds.MACE_SMASH_GROUND.get();
        level.playSound(null, player.getX(), player.getY(), player.getZ(), sound, player.getSoundSource(), 1.0F, 1.0F);
        TrialEvents.send(level, TrialEvents.SMASH_ATTACK, Later.onPos(target), 750);
        for (LivingEntity other : level.getEntitiesOfClass(LivingEntity.class, target.getBoundingBox().inflate(SMASH_RADIUS), entity -> isThrownBack(player, target, entity))) {
            Vector3d way = other.position().subtract(target.position());
            double power = (SMASH_RADIUS - way.length()) * SMASH_POWER * (heavy ? 2 : 1) * (1.0D - other.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE));
            if (power > 0.0D) {
                Vector3d push = way.normalize().scale(power);
                other.push(push.x, SMASH_POWER, push.z);
                if (other instanceof ServerPlayerEntity thrown) {
                    thrown.connection.send(new SEntityVelocityPacket(thrown));
                }
            }
        }
    }

    private static boolean isThrownBack(PlayerEntity player, Entity target, LivingEntity entity) {
        return !entity.isSpectator() && entity != player && entity != target && !player.isAlliedTo(entity)
                && !(entity instanceof TameableEntity pet && pet.isTame() && player.getUUID().equals(pet.getOwnerUUID()))
                && !(entity instanceof ArmorStandEntity stand && stand.isMarker())
                && target.distanceToSqr(entity) <= SMASH_RADIUS * SMASH_RADIUS;
    }

    @Override
    public int getEnchantmentValue() {
        return 15;
    }

    @Override
    public boolean canApplyAtEnchantingTable(ItemStack stack, Enchantment enchantment) {
        return super.canApplyAtEnchantingTable(stack, enchantment) || enchantment == Enchantments.FIRE_ASPECT;
    }

    @Override
    public boolean isValidRepairItem(ItemStack stack, ItemStack repair) {
        return Later.is(repair, ModItems.BREEZE_ROD.get());
    }

    @Override
    public Multimap<Attribute, AttributeModifier> getDefaultAttributeModifiers(EquipmentSlotType slot) {
        return slot == EquipmentSlotType.MAINHAND ? this.modifiers : super.getDefaultAttributeModifiers(slot);
    }
}
