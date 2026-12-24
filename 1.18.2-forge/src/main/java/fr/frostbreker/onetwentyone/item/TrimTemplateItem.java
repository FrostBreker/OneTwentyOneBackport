package fr.frostbreker.onetwentyone.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** An armor trim template. The smithing table that uses it comes from OneTwenty Backport. */
public class TrimTemplateItem extends Item {
    private final String pattern;

    public TrimTemplateItem(String pattern) {
        super(new Item.Properties());
        this.pattern = pattern;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> lines, TooltipFlag flag) {
        lines.add(new TranslatableComponent("trim_pattern.onetwentyone." + this.pattern).withStyle(ChatFormatting.GRAY));
        lines.add(TextComponent.EMPTY);
        lines.add(new TranslatableComponent("item.onetwentyone.smithing_template.applies_to").withStyle(ChatFormatting.GRAY));
        lines.add(new TextComponent(" ").append(new TranslatableComponent("item.onetwentyone.smithing_template.armor_trim.applies_to").withStyle(ChatFormatting.BLUE)));
        lines.add(new TranslatableComponent("item.onetwentyone.smithing_template.ingredients").withStyle(ChatFormatting.GRAY));
        lines.add(new TextComponent(" ").append(new TranslatableComponent("item.onetwentyone.smithing_template.armor_trim.ingredients").withStyle(ChatFormatting.BLUE)));
    }
}
