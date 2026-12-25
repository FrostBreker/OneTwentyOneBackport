package fr.frostbreker.onetwentyone.bundle;

import fr.frostbreker.onetwentyone.common.compat.ItemProps;
import fr.frostbreker.onetwentyone.common.item.ModItem;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.BannerPattern;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.util.List;

/** Draws its pattern on a banner in the crafting grid, since this version has no loom. It is not used up. */
public class BannerPatternItem extends ModItem {
    private final BannerPattern pattern;

    public BannerPatternItem(BannerPattern pattern, ItemProps properties) {
        super(properties);
        this.pattern = pattern;
    }

    public BannerPattern getPattern() {
        return this.pattern;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, @Nullable World level, List<String> lines, ITooltipFlag flag) {
        lines.add(TextFormatting.GRAY + I18n.format(this.getTranslationKey() + ".desc"));
    }
}
