package fr.frostbreker.onetwentyone.mounts.spear;

import com.github.bsideup.jabel.Desugar;
import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import fr.frostbreker.onetwentyone.init.ModSounds;
import net.minecraft.block.BlockState;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentType;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.enchantment.IVanishable;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.attributes.Attribute;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.IItemTier;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.UseAction;
import net.minecraft.item.crafting.IRecipeType;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import javax.annotation.Nullable;

/**
 * A left click stabs everything along the look; holding the right click lowers the spear, which then hurts by the speed of its bearer.
 * It is not a TieredItem: piglins would raise it like a sword.
 */
public class SpearItem extends Item implements IVanishable {
    public static final float FORWARD_MOVEMENT = 0.38F;

    private final IItemTier tier;
    private final Charge charge;
    private final boolean wood;
    private final int burnTime;
    private final Multimap<Attribute, AttributeModifier> modifiers;

    /** What a charge can do and for how long. Times are in ticks after the delay, speeds in blocks per second. */
    @Desugar
    public record Charge(int attackTicks, float damageMultiplier, int delay, Rule dismount, Rule knockback, Rule damage) {
        public static Charge of(double attack, double multiplier, double delay, double dismountTime, double dismountSpeed,
                                double knockbackTime, double knockbackSpeed, double damageTime, double damageSpeed) {
            return new Charge(ticks(attack), (float) multiplier, ticks(delay), new Rule(ticks(dismountTime), dismountSpeed),
                    new Rule(ticks(knockbackTime), knockbackSpeed), new Rule(ticks(damageTime), damageSpeed));
        }

        private static int ticks(double seconds) {
            return (int) (seconds * 20.0D);
        }

        /** How long the spear stays dangerous, the time to lower it included. */
        public int duration() {
            return this.delay + this.damage.ticks;
        }
    }

    @Desugar
    public record Rule(int ticks, double speed) {
        public boolean test(int elapsed, double actual, double factor) {
            return elapsed <= this.ticks && actual >= this.speed * factor;
        }
    }

    public SpearItem(IItemTier tier, Charge charge, double attackSeconds, boolean wood, int burnTime, Properties properties) {
        super(properties.defaultDurability(tier.getUses()));
        this.tier = tier;
        this.charge = charge;
        this.wood = wood;
        this.burnTime = burnTime;
        this.modifiers = ImmutableMultimap.of(
                Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_UUID, "Weapon modifier", tier.getAttackDamageBonus(), AttributeModifier.Operation.ADDITION),
                Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_UUID, "Weapon modifier", 1.0D / attackSeconds - 4.0D, AttributeModifier.Operation.ADDITION));
    }

    public Charge getCharge() {
        return this.charge;
    }

    public SoundEvent getUseSound() {
        return (this.wood ? ModSounds.SPEAR_WOOD_USE : ModSounds.SPEAR_USE).get();
    }

    public SoundEvent getAttackSound() {
        return (this.wood ? ModSounds.SPEAR_WOOD_ATTACK : ModSounds.SPEAR_ATTACK).get();
    }

    public SoundEvent getHitSound() {
        return (this.wood ? ModSounds.SPEAR_WOOD_HIT : ModSounds.SPEAR_HIT).get();
    }

    @Override
    public ActionResult<ItemStack> use(World level, PlayerEntity player, Hand hand) {
        player.startUsingItem(hand);
        level.playSound(player, player.getX(), player.getY(), player.getZ(), this.getUseSound(), player.getSoundSource(), 1.0F, 1.0F);
        return ActionResult.consume(player.getItemInHand(hand));
    }

    @Override
    public void onUseTick(World level, LivingEntity user, ItemStack stack, int remaining) {
        if (!level.isClientSide) {
            SpearCombat.charge(this, stack, user, this.getUseDuration(stack) - remaining);
        }
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return 72000;
    }

    @Override
    public UseAction getUseAnimation(ItemStack stack) {
        return UseAction.NONE;
    }

    @Override
    public boolean canAttackBlock(BlockState state, World level, BlockPos pos, PlayerEntity player) {
        return false;
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        stack.hurtAndBreak(1, attacker, wearer -> wearer.broadcastBreakEvent(EquipmentSlotType.MAINHAND));
        return true;
    }

    @Override
    public int getEnchantmentValue() {
        return this.tier.getEnchantmentValue();
    }

    @Override
    public boolean isValidRepairItem(ItemStack stack, ItemStack repair) {
        return this.tier.getRepairIngredient().test(repair) || super.isValidRepairItem(stack, repair);
    }

    /** Everything a sword takes but the sweep. */
    @Override
    public boolean canApplyAtEnchantingTable(ItemStack stack, Enchantment enchantment) {
        return super.canApplyAtEnchantingTable(stack, enchantment) || enchantment.category == EnchantmentType.WEAPON && enchantment != Enchantments.SWEEPING_EDGE;
    }

    @Override
    public int getBurnTime(ItemStack stack, @Nullable IRecipeType<?> type) {
        return this.burnTime;
    }

    @Override
    public Multimap<Attribute, AttributeModifier> getDefaultAttributeModifiers(EquipmentSlotType slot) {
        return slot == EquipmentSlotType.MAINHAND ? this.modifiers : super.getDefaultAttributeModifiers(slot);
    }
}
