package fr.frostbreker.onetwentyone.item;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.init.ModEffects;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumAction;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.List;

public class ItemOminousBottle extends Item {
    public ItemOminousBottle() {
        this.setRegistryName(OneTwentyOneMod.id("ominous_bottle"));
        this.setTranslationKey(OneTwentyOneMod.MOD_ID + ".ominous_bottle");
        this.setCreativeTab(OneTwentyOneMod.TAB);
    }

    @Override
    public ItemStack onItemUseFinish(ItemStack stack, World world, EntityLivingBase entity) {
        if (!world.isRemote) {
            entity.addPotionEffect(new PotionEffect(ModEffects.TRIAL_OMEN, 36000, 0));
        }
        if (!(entity instanceof EntityPlayer) || !((EntityPlayer) entity).capabilities.isCreativeMode) {
            stack.shrink(1);
        }
        return stack;
    }

    @Override public int getMaxItemUseDuration(ItemStack stack) { return 32; }
    @Override public EnumAction getItemUseAction(ItemStack stack) { return EnumAction.DRINK; }
    @Override public EnumRarity getRarity(ItemStack stack) { return EnumRarity.UNCOMMON; }
    @Override public boolean hasEffect(ItemStack stack) { return true; }

    @Override
    public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
        player.setActiveHand(hand);
        return new ActionResult<>(EnumActionResult.SUCCESS, player.getHeldItem(hand));
    }

    @Override
    public void addInformation(ItemStack stack, @Nullable World worldIn, List<String> tooltip, ITooltipFlag flagIn) {
        tooltip.add(TextFormatting.BLUE + "Trial Omen I (30:00)");
    }
}
