package fr.frostbreker.onetwentyone.mounts.spear;

import com.github.bsideup.jabel.Desugar;
import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import fr.frostbreker.onetwentyone.common.compat.ItemProps;
import fr.frostbreker.onetwentyone.common.item.ModItem;
import fr.frostbreker.onetwentyone.compat.Cliffs;
import fr.frostbreker.onetwentyone.compat.Nether;
import fr.frostbreker.onetwentyone.copper.CopperItems;
import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.mounts.client.SpearClient;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnumEnchantmentType;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Enchantments;
import net.minecraft.init.Items;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * A left click stabs everything along the look; holding the right click lowers the spear, which then hurts by the speed of its bearer.
 */
public class SpearItem extends ModItem {
    public static final float FORWARD_MOVEMENT = 0.38F;

    private final ToolMaterial tier;
    private final Charge charge;
    private final boolean wood;
    private final int burnTime;
    private final Multimap<String, AttributeModifier> modifiers;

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

    public SpearItem(ToolMaterial tier, Charge charge, double attackSeconds, boolean wood, int burnTime, ItemProps properties) {
        super(properties.durability(tier.getMaxUses()));
        this.tier = tier;
        this.charge = charge;
        this.wood = wood;
        this.burnTime = burnTime;
        this.modifiers = ImmutableMultimap.of(
                SharedMonsterAttributes.ATTACK_DAMAGE.getName(), new AttributeModifier(ATTACK_DAMAGE_MODIFIER, "Weapon modifier", tier.getAttackDamage(), 0),
                SharedMonsterAttributes.ATTACK_SPEED.getName(), new AttributeModifier(ATTACK_SPEED_MODIFIER, "Weapon modifier", 1.0D / attackSeconds - 4.0D, 0));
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
    public ActionResult<ItemStack> onItemRightClick(World level, EntityPlayer player, EnumHand hand) {
        player.setActiveHand(hand);
        level.playSound(player, player.posX, player.posY, player.posZ, this.getUseSound(), player.getSoundCategory(), 1.0F, 1.0F);
        return new ActionResult<>(EnumActionResult.SUCCESS, player.getHeldItem(hand));
    }

    @Override
    public void onUsingTick(ItemStack stack, EntityLivingBase user, int remaining) {
        if (!user.world.isRemote) {
            SpearCombat.charge(this, stack, user, this.getMaxItemUseDuration(stack) - remaining);
        }
    }

    @Override
    public int getMaxItemUseDuration(ItemStack stack) {
        return 72000;
    }

    @Override
    public EnumAction getItemUseAction(ItemStack stack) {
        return EnumAction.NONE;
    }

    /** A spear never digs. */
    @Override
    public boolean onBlockStartBreak(ItemStack stack, BlockPos pos, EntityPlayer player) {
        return true;
    }

    @Override
    public boolean canDestroyBlockInCreative(World level, BlockPos pos, ItemStack stack, EntityPlayer player) {
        return false;
    }

    /** The stab of a spear lasts as long as the rest it asks for: the client counts it on its own. */
    @Override
    public boolean onEntitySwing(EntityLivingBase entity, ItemStack stack) {
        if (entity.world.isRemote && entity.getHeldItemMainhand() == stack) {
            SpearClient.onSwing(entity);
            return true;
        }
        return false;
    }

    @Override
    public boolean hitEntity(ItemStack stack, EntityLivingBase target, EntityLivingBase attacker) {
        stack.damageItem(1, attacker);
        return true;
    }

    @Override
    public int getItemEnchantability() {
        return this.tier.getEnchantability();
    }

    @Override
    public boolean getIsRepairable(ItemStack stack, ItemStack repair) {
        Item needed = this.tier == Nether.TOOLS ? Nether.item("netherite_ingot") : this.tier == CopperItems.TOOLS ? Cliffs.item("copper_ingot") : this.tier.getRepairItemStack().getItem();
        return needed != Items.AIR && repair.getItem() == needed || super.getIsRepairable(stack, repair);
    }

    /** Everything a sword takes but the sweep. */
    @Override
    public boolean canApplyAtEnchantingTable(ItemStack stack, Enchantment enchantment) {
        return super.canApplyAtEnchantingTable(stack, enchantment) || enchantment.type == EnumEnchantmentType.WEAPON && enchantment != Enchantments.SWEEPING;
    }

    @Override
    public int getItemBurnTime(ItemStack stack) {
        return this.burnTime;
    }

    @Override
    public Multimap<String, AttributeModifier> getItemAttributeModifiers(EntityEquipmentSlot slot) {
        return slot == EntityEquipmentSlot.MAINHAND ? this.modifiers : super.getItemAttributeModifiers(slot);
    }
}
