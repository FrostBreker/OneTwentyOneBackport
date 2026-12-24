package fr.frostbreker.onetwentyone.client;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.network.ModNetwork;
import fr.frostbreker.onetwentyone.network.OpenMountPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenOpenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** The inventory key opens the chest of a boat and the bags of a nautilus while their owner rides them. */
@Mod.EventBusSubscriber(modid = OneTwentyOneMod.MOD_ID, value = Dist.CLIENT)
public final class MountInventoryKey {
    private MountInventoryKey() {
    }

    @SubscribeEvent
    public static void onScreen(ScreenOpenEvent event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (event.getScreen() instanceof InventoryScreen && minecraft.player != null && OpenMountPacket.hasInventory(minecraft.player.getVehicle())) {
            event.setCanceled(true);
            ModNetwork.CHANNEL.sendToServer(new OpenMountPacket());
        }
    }
}
