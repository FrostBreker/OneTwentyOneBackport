package fr.frostbreker.onetwentyone.item;

import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.UseAction;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.stats.Stats;
import net.minecraft.util.ActionResult;
import net.minecraft.util.DrinkHelper;
import net.minecraft.util.Hand;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.List;

public class OminousBottleItem extends Item {
    public OminousBottleItem(Properties properties) {
        super(properties);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, World level, LivingEntity entity) {
        if (entity instanceof ServerPlayerEntity) {
            ServerPlayerEntity sp = (ServerPlayerEntity) entity;
            CriteriaTriggers.CONSUME_ITEM.trigger(sp, stack);
            sp.awardStat(Stats.ITEM_USED.get(this));
        }
        if (!level.isClientSide) {
            int amp = stack.hasTag() ? Math.min(4, Math.max(0, stack.getTag().getInt("ominous_bottle_amplifier"))) : 0;
            entity.addEffect(new EffectInstance(Effects.BAD_OMEN, 120000, amp, false, true, true));
        }
        if (!(entity instanceof PlayerEntity) || !((PlayerEntity) entity).abilities.instabuild) {
            stack.shrink(1);
        }
        return stack;
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return 32;
    }

    @Override
    public UseAction getUseAnimation(ItemStack stack) {
        return UseAction.DRINK;
    }

    @Override
    public SoundEvent getDrinkingSound() {
        return SoundEvents.GENERIC_DRINK;
    }

    @Override
    public ActionResult<ItemStack> use(World level, PlayerEntity player, Hand hand) {
        return DrinkHelper.useDrink(level, player, hand);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable World level, List<ITextComponent> tooltip, ITooltipFlag flag) {
        int amp = stack.hasTag() ? Math.min(4, Math.max(0, stack.getTag().getInt("ominous_bottle_amplifier"))) : 0;
        String[] romans = {"I", "II", "III", "IV", "V"};
        tooltip.add(new StringTextComponent("Bad Omen " + romans[amp] + " (1:40:00)").withStyle(TextFormatting.BLUE));
    }
}
