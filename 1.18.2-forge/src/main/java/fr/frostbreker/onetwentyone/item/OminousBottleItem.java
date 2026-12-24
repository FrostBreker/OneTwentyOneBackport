package fr.frostbreker.onetwentyone.item;

import fr.frostbreker.onetwentyone.init.ModItems;
import fr.frostbreker.onetwentyone.init.ModSounds;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffectUtil;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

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

    private static MobEffectInstance omen(ItemStack stack) {
        int amplifier = stack.getTag() == null ? 0 : Mth.clamp(stack.getTag().getInt(AMPLIFIER), 0, 4);
        return new MobEffectInstance(MobEffects.BAD_OMEN, 120000, amplifier, false, false, true);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (entity instanceof ServerPlayer player) {
            CriteriaTriggers.CONSUME_ITEM.trigger(player, stack);
            player.awardStat(Stats.ITEM_USED.get(this));
        }
        if (!level.isClientSide) {
            level.playSound(null, entity.blockPosition(), ModSounds.OMINOUS_BOTTLE_DISPOSE.get(), entity.getSoundSource(), 1.0F, 1.0F);
            entity.addEffect(omen(stack));
        }
        if (!(entity instanceof Player player) || !player.getAbilities().instabuild) {
            stack.shrink(1);
        }
        return stack;
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return 32;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.DRINK;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        return ItemUtils.startUsingInstantly(level, player, hand);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> lines, TooltipFlag flag) {
        MobEffectInstance omen = omen(stack);
        Component name = new TranslatableComponent(omen.getDescriptionId());
        if (omen.getAmplifier() > 0) {
            name = new TranslatableComponent("potion.withAmplifier", name, new TranslatableComponent("potion.potency." + omen.getAmplifier()));
        }
        lines.add(new TranslatableComponent("potion.withDuration", name, MobEffectUtil.formatDuration(omen, 1.0F)).withStyle(omen.getEffect().getCategory().getTooltipFormatting()));
    }
}
