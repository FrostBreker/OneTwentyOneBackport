package fr.frostbreker.onetwentyone.item;

import fr.frostbreker.onetwentyone.common.compat.C;
import fr.frostbreker.onetwentyone.common.compat.ItemProps;
import fr.frostbreker.onetwentyone.common.item.ModItem;
import fr.frostbreker.onetwentyone.init.ModEffects;
import fr.frostbreker.onetwentyone.init.ModItems;
import fr.frostbreker.onetwentyone.init.ModSounds;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.EnumAction;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.stats.StatList;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.List;

/** Gives Bad Omen, of a level written in the bottle, for an hour and forty minutes. */
public class OminousBottleItem extends ModItem {
    private static final String AMPLIFIER = "ominous_bottle_amplifier";

    public OminousBottleItem(ItemProps properties) {
        super(properties);
    }

    public static ItemStack withAmplifier(int amplifier) {
        ItemStack stack = new ItemStack(ModItems.OMINOUS_BOTTLE.get());
        if (amplifier > 0) {
            C.getOrCreateTag(stack).setInteger(AMPLIFIER, amplifier);
        }
        return stack;
    }

    private static PotionEffect omen(ItemStack stack) {
        int amplifier = stack.getTagCompound() == null ? 0 : MathHelper.clamp(stack.getTagCompound().getInteger(AMPLIFIER), 0, 4);
        return new PotionEffect(ModEffects.BAD_OMEN.get(), 120000, amplifier, false, false);
    }

    @Override
    public ItemStack onItemUseFinish(ItemStack stack, World level, EntityLivingBase entity) {
        if (entity instanceof EntityPlayerMP player) {
            CriteriaTriggers.CONSUME_ITEM.trigger(player, stack);
            player.addStat(StatList.getObjectUseStats(this));
        }
        if (!level.isRemote) {
            level.playSound(null, entity.getPosition(), ModSounds.OMINOUS_BOTTLE_DISPOSE.get(), entity.getSoundCategory(), 1.0F, 1.0F);
            entity.addPotionEffect(omen(stack));
        }
        if (!(entity instanceof EntityPlayer player) || !player.capabilities.isCreativeMode) {
            stack.shrink(1);
        }
        return stack;
    }

    @Override
    public int getMaxItemUseDuration(ItemStack stack) {
        return 32;
    }

    @Override
    public EnumAction getItemUseAction(ItemStack stack) {
        return EnumAction.DRINK;
    }

    @Override
    public ActionResult<ItemStack> onItemRightClick(World level, EntityPlayer player, EnumHand hand) {
        player.setActiveHand(hand);
        return new ActionResult<>(EnumActionResult.SUCCESS, player.getHeldItem(hand));
    }

    @Override
    public void addInformation(ItemStack stack, @Nullable World level, List<String> lines, ITooltipFlag flag) {
        PotionEffect omen = omen(stack);
        String name = net.minecraft.util.text.translation.I18n.translateToLocal(omen.getEffectName());
        if (omen.getAmplifier() > 0) {
            name += " " + net.minecraft.util.text.translation.I18n.translateToLocal("potion.potency." + omen.getAmplifier());
        }
        lines.add(TextFormatting.RED + name + " (" + Potion.getPotionDurationString(omen, 1.0F) + ")");
    }
}
