package fr.frostbreker.onetwentyone.item;

import fr.frostbreker.onetwentyone.init.ModItems;
import fr.frostbreker.onetwentyone.init.ModSounds;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.UseAction;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.EffectUtils;
import net.minecraft.potion.Effects;
import net.minecraft.stats.Stats;
import net.minecraft.util.ActionResult;
import net.minecraft.util.DrinkHelper;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.List;

/** Gives Bad Omen, of a level written in the bottle, for an hour and forty minutes. */
public class OminousBottleItem extends Item {
    private static final String AMPLIFIER = "ominous_bottle_amplifier";

    public OminousBottleItem(Properties properties) {
        super(properties);
    }

    public static ItemStack withAmplifier(int amplifier) {
        ItemStack stack = new ItemStack(ModItems.OMINOUS_BOTTLE.get());
        if (amplifier > 0) {
            stack.getOrCreateTag().putInt(AMPLIFIER, amplifier);
        }
        return stack;
    }

    private static EffectInstance omen(ItemStack stack) {
        int amplifier = stack.getTag() == null ? 0 : MathHelper.clamp(stack.getTag().getInt(AMPLIFIER), 0, 4);
        return new EffectInstance(Effects.BAD_OMEN, 120000, amplifier, false, false, true);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, World level, LivingEntity entity) {
        if (entity instanceof ServerPlayerEntity player) {
            CriteriaTriggers.CONSUME_ITEM.trigger(player, stack);
            player.awardStat(Stats.ITEM_USED.get(this));
        }
        if (!level.isClientSide) {
            level.playSound(null, entity.blockPosition(), ModSounds.OMINOUS_BOTTLE_DISPOSE.get(), entity.getSoundSource(), 1.0F, 1.0F);
            entity.addEffect(omen(stack));
        }
        if (!(entity instanceof PlayerEntity player) || !player.abilities.instabuild) {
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
    public ActionResult<ItemStack> use(World level, PlayerEntity player, Hand hand) {
        return DrinkHelper.useDrink(level, player, hand);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable World level, List<ITextComponent> lines, ITooltipFlag flag) {
        EffectInstance omen = omen(stack);
        ITextComponent name = new TranslationTextComponent(omen.getDescriptionId());
        if (omen.getAmplifier() > 0) {
            name = new TranslationTextComponent("potion.withAmplifier", name, new TranslationTextComponent("potion.potency." + omen.getAmplifier()));
        }
        lines.add(new TranslationTextComponent("potion.withDuration", name, EffectUtils.formatDuration(omen, 1.0F)).withStyle(omen.getEffect().getCategory().getTooltipFormatting()));
    }
}
