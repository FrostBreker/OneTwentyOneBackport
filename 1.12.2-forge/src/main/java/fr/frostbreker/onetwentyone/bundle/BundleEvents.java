package fr.frostbreker.onetwentyone.bundle;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.compat.Cliffs;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/** Turns the bundle of Caves and Cliffs Backport, which works like in 1.17, into the one of this mod. */
@Mod.EventBusSubscriber(modid = OneTwentyOneMod.MOD_ID)
public final class BundleEvents {
    private BundleEvents() {
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.world.isRemote || !Bundles.isEnabled()) {
            return;
        }
        Item old = Cliffs.item("bundle");
        if (old == Items.AIR) {
            return;
        }
        InventoryPlayer inventory = event.player.inventory;
        for (int slot = 0; slot < inventory.getSizeInventory(); slot++) {
            ItemStack stack = inventory.getStackInSlot(slot);
            if (stack.getItem() == old) {
                ItemStack bundle = new ItemStack(Bundles.BUNDLE.get());
                bundle.setTagCompound(stack.getTagCompound());
                inventory.setInventorySlotContents(slot, bundle);
            }
        }
    }
}
