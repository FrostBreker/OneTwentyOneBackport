package fr.frostbreker.onetwentyone.item;

import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.List;

/** An armor trim template. The smithing table that uses it comes from OneTwenty Backport. */
public class TrimTemplateItem extends Item {
    private final String pattern;

    public TrimTemplateItem(String pattern) {
        super(new Item.Properties());
        this.pattern = pattern;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable World level, List<ITextComponent> lines, ITooltipFlag flag) {
        lines.add(new TranslationTextComponent("trim_pattern.onetwentyone." + this.pattern).withStyle(TextFormatting.GRAY));
        lines.add(StringTextComponent.EMPTY);
        lines.add(new TranslationTextComponent("item.onetwentyone.smithing_template.applies_to").withStyle(TextFormatting.GRAY));
        lines.add(new StringTextComponent(" ").append(new TranslationTextComponent("item.onetwentyone.smithing_template.armor_trim.applies_to").withStyle(TextFormatting.BLUE)));
        lines.add(new TranslationTextComponent("item.onetwentyone.smithing_template.ingredients").withStyle(TextFormatting.GRAY));
        lines.add(new StringTextComponent(" ").append(new TranslationTextComponent("item.onetwentyone.smithing_template.armor_trim.ingredients").withStyle(TextFormatting.BLUE)));
    }
}
