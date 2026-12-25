package fr.frostbreker.onetwentyone.bundle.client;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.bundle.BundleItem;
import fr.frostbreker.onetwentyone.bundle.BundleView;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraftforge.client.event.RenderTooltipEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

import java.util.Collections;

/** This version only shows text in a tooltip: empty lines keep the place under the name free, and the contents are drawn over them. */
@Mod.EventBusSubscriber(modid = OneTwentyOneMod.MOD_ID, value = Side.CLIENT)
public final class BundleTooltipEvents {
    private static final int LINE = 10;
    private static final int DEPTH = 300;

    /** The name of the chosen item is a tooltip too, and the game takes it for one of the bundle. */
    private static boolean isDrawing;

    private BundleTooltipEvents() {
    }

    private static int lines(BundleTooltip tooltip) {
        return (tooltip.getHeight() + LINE - 1) / LINE;
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onTooltip(ItemTooltipEvent event) {
        FontRenderer font = Minecraft.getMinecraft().fontRenderer;
        if (!(event.getItemStack().getItem() instanceof BundleItem) || font == null) {
            return;
        }
        BundleTooltip tooltip = new BundleTooltip(BundleView.of(event.getItemStack()));
        String wide = String.join("", Collections.nCopies(tooltip.getWidth(font) / font.getStringWidth(" "), " "));
        for (int i = lines(tooltip); i > 0; i--) {
            event.getToolTip().add(Math.min(1, event.getToolTip().size()), wide);
        }
    }

    @SubscribeEvent
    public static void onDrawn(RenderTooltipEvent.PostText event) {
        if (event.getStack().getItem() instanceof BundleItem && !isDrawing) {
            isDrawing = true;
            try {
                // Two more pixels are free under the first line.
                new BundleTooltip(BundleView.of(event.getStack())).renderImage(event.getFontRenderer(), event.getX(), event.getY() + LINE + 2, DEPTH);
            } finally {
                isDrawing = false;
            }
        }
    }
}
