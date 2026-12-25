package fr.frostbreker.onetwentyone.bundle;

import com.github.bsideup.jabel.Desugar;
import net.minecraft.item.ItemStack;

import java.util.List;

/** What the tooltip of a bundle shows. */
@Desugar
public record BundleView(List<ItemStack> items, int weight, int chosen) {
    public static BundleView of(ItemStack bundle) {
        return new BundleView(BundleActions.contents(bundle), BundleActions.weight(bundle), BundleActions.chosen(bundle));
    }
}
