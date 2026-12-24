package fr.frostbreker.onetwentyone.bundle;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.compat.Cliffs;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Turns the bundle of Caves and Cliffs Backport, which works like in 1.17, into the one of this mod. */
@Mod.EventBusSubscriber(modid = OneTwentyOneMod.MOD_ID)
public final class BundleEvents {
    private BundleEvents() {
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.level.isClientSide || !Bundles.isEnabled()) {
            return;
        }
        Item old = Cliffs.item("bundle");
        if (old == Items.AIR) {
            return;
        }
        PlayerInventory inventory = event.player.inventory;
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (stack.getItem() == old) {
                ItemStack bundle = new ItemStack(Bundles.BUNDLE.get());
                bundle.setTag(stack.getTag());
                inventory.setItem(slot, bundle);
            }
        }
    }
}
