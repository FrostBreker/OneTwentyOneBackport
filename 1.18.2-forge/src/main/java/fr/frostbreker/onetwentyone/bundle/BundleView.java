package fr.frostbreker.onetwentyone.bundle;

import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/** What the tooltip of a bundle shows. */
public record BundleView(List<ItemStack> items, int weight, int chosen) implements TooltipComponent {
}
