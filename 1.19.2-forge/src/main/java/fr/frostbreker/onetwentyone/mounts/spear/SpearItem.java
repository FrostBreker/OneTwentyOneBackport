package fr.frostbreker.onetwentyone.mounts.spear;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.mounts.client.SpearExtensions;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.Vanishable;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

/**
 * A left click stabs everything along the look; holding the right click lowers the spear, which then hurts by the speed of its bearer.
 * It is not a TieredItem: piglins would raise it like a sword.
 */
public class SpearItem extends Item implements Vanishable {
    public static final float FORWARD_MOVEMENT = 0.38F;

    private final Tier tier;
    private final Charge charge;
    private final boolean wood;
    private final int burnTime;
    private final Multimap<Attribute, AttributeModifier> modifiers;

    /** What a charge can do and for how long. Times are in ticks after the delay, speeds in blocks per second. */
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

    public record Rule(int ticks, double speed) {
        public boolean test(int elapsed, double actual, double factor) {
            return elapsed <= this.ticks && actual >= this.speed * factor;
        }
    }

    public SpearItem(Tier tier, Charge charge, double attackSeconds, boolean wood, int burnTime, Properties properties) {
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
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        player.startUsingItem(hand);
        level.playSound(player, player.getX(), player.getY(), player.getZ(), this.getUseSound(), player.getSoundSource(), 1.0F, 1.0F);
        return InteractionResultHolder.consume(player.getItemInHand(hand));
    }

    @Override
    public void onUseTick(Level level, LivingEntity user, ItemStack stack, int remaining) {
        if (!level.isClientSide) {
            SpearCombat.charge(this, stack, user, this.getUseDuration(stack) - remaining);
        }
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return 72000;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.CUSTOM;
    }

    @Override
    public boolean canAttackBlock(BlockState state, Level level, BlockPos pos, Player player) {
        return false;
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        stack.hurtAndBreak(1, attacker, wearer -> wearer.broadcastBreakEvent(EquipmentSlot.MAINHAND));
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
        return super.canApplyAtEnchantingTable(stack, enchantment) || enchantment.category == EnchantmentCategory.WEAPON && enchantment != Enchantments.SWEEPING_EDGE;
    }

    @Override
    public int getBurnTime(ItemStack stack, @Nullable RecipeType<?> type) {
        return this.burnTime;
    }

    @Override
    public Multimap<Attribute, AttributeModifier> getDefaultAttributeModifiers(EquipmentSlot slot) {
        return slot == EquipmentSlot.MAINHAND ? this.modifiers : super.getDefaultAttributeModifiers(slot);
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new SpearExtensions());
    }
}
