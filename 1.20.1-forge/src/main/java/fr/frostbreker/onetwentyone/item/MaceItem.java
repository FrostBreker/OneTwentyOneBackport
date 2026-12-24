package fr.frostbreker.onetwentyone.item;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import fr.frostbreker.onetwentyone.init.ModEnchantments;
import fr.frostbreker.onetwentyone.init.ModItems;
import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.trial.TrialEvents;
import fr.frostbreker.onetwentyone.wind.WindBurst;
import fr.frostbreker.onetwentyone.wind.WindImpulse;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Vanishable;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** The mace: the higher the fall, the harder the blow, and a blow that lands stops the fall. */
public class MaceItem extends Item implements Vanishable {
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
    public boolean canAttackBlock(BlockState state, Level level, BlockPos pos, Player player) {
        return !player.isCreative();
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        boolean smash = canSmash(attacker);
        if (smash && attacker instanceof ServerPlayer player) {
            smash(player, target);
        }
        int burst = EnchantmentHelper.getItemEnchantmentLevel(ModEnchantments.WIND_BURST.get(), stack);
        if (smash && burst > 0 && attacker.level() instanceof ServerLevel level && !(attacker instanceof Player player && player.getAbilities().flying)) {
            float power = burst == 1 ? 1.2F : burst == 2 ? 1.75F : burst == 3 ? 2.2F : 1.5F + 0.35F * (burst - 1);
            WindBurst.explode(level, null, attacker.position(), 3.5F, power, ModSounds.WIND_CHARGE_WIND_BURST.get());
        }
        stack.hurtAndBreak(1, attacker, wearer -> wearer.broadcastBreakEvent(EquipmentSlot.MAINHAND));
        if (smash) {
            attacker.resetFallDistance();
        }
        return true;
    }

    private static void smash(ServerPlayer player, LivingEntity target) {
        ServerLevel level = player.serverLevel();
        boolean heavy = player.fallDistance > 5.0F;
        WindImpulse.onSmash(player);
        player.setDeltaMovement(player.getDeltaMovement().x, 0.01D, player.getDeltaMovement().z);
        player.connection.send(new ClientboundSetEntityMotionPacket(player));
        SoundEvent sound = !target.onGround() ? ModSounds.MACE_SMASH_AIR.get() : heavy ? ModSounds.MACE_SMASH_GROUND_HEAVY.get() : ModSounds.MACE_SMASH_GROUND.get();
        level.playSound(null, player.getX(), player.getY(), player.getZ(), sound, player.getSoundSource(), 1.0F, 1.0F);
        TrialEvents.send(level, TrialEvents.SMASH_ATTACK, target.getOnPos(), 750);
        for (LivingEntity other : level.getEntitiesOfClass(LivingEntity.class, target.getBoundingBox().inflate(SMASH_RADIUS), entity -> isThrownBack(player, target, entity))) {
            Vec3 way = other.position().subtract(target.position());
            double power = (SMASH_RADIUS - way.length()) * SMASH_POWER * (heavy ? 2 : 1) * (1.0D - other.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE));
            if (power > 0.0D) {
                Vec3 push = way.normalize().scale(power);
                other.push(push.x, SMASH_POWER, push.z);
                if (other instanceof ServerPlayer thrown) {
                    thrown.connection.send(new ClientboundSetEntityMotionPacket(thrown));
                }
            }
        }
    }

    private static boolean isThrownBack(Player player, Entity target, LivingEntity entity) {
        return !entity.isSpectator() && entity != player && entity != target && !player.isAlliedTo(entity)
                && !(entity instanceof TamableAnimal pet && pet.isTame() && player.getUUID().equals(pet.getOwnerUUID()))
                && !(entity instanceof ArmorStand stand && stand.isMarker())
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
        return repair.is(ModItems.BREEZE_ROD.get());
    }

    @Override
    public Multimap<Attribute, AttributeModifier> getDefaultAttributeModifiers(EquipmentSlot slot) {
        return slot == EquipmentSlot.MAINHAND ? this.modifiers : super.getDefaultAttributeModifiers(slot);
    }
}
