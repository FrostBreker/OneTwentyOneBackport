package fr.frostbreker.onetwentyone.item;

import fr.frostbreker.onetwentyone.common.compat.C;
import fr.frostbreker.onetwentyone.common.compat.ItemProps;
import fr.frostbreker.onetwentyone.common.item.ModItem;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.List;

/** An armor trim template. The smithing table that uses it comes from OneTwenty Backport. */
public class TrimTemplateItem extends ModItem {
    private final String pattern;

    public TrimTemplateItem(String pattern) {
        super(new ItemProps());
        this.pattern = pattern;
    }

    @Override
    public void addInformation(ItemStack stack, @Nullable World level, List<String> lines, ITooltipFlag flag) {
        lines.add(C.line(TextFormatting.GRAY, "trim_pattern.onetwentyone." + this.pattern));
        lines.add("");
        lines.add(C.line(TextFormatting.GRAY, "item.onetwentyone.smithing_template.applies_to"));
        lines.add(" " + C.line(TextFormatting.BLUE, "item.onetwentyone.smithing_template.armor_trim.applies_to"));
        lines.add(C.line(TextFormatting.GRAY, "item.onetwentyone.smithing_template.ingredients"));
        lines.add(" " + C.line(TextFormatting.BLUE, "item.onetwentyone.smithing_template.armor_trim.ingredients"));
    }
}
