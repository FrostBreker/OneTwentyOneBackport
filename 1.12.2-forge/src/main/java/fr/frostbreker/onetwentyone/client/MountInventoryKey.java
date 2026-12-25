package fr.frostbreker.onetwentyone.client;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.network.ModNetwork;
import fr.frostbreker.onetwentyone.network.OpenMountPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

/** The inventory key opens the chest of a boat and the bags of a nautilus while their owner rides them. */
@Mod.EventBusSubscriber(modid = OneTwentyOneMod.MOD_ID, value = Side.CLIENT)
public final class MountInventoryKey {
    private MountInventoryKey() {
    }

    @SubscribeEvent
    public static void onScreen(GuiOpenEvent event) {
        Minecraft minecraft = Minecraft.getMinecraft();
        if (event.getGui() instanceof GuiInventory && minecraft.player != null && OpenMountPacket.hasInventory(minecraft.player.getRidingEntity())) {
            event.setCanceled(true);
            ModNetwork.sendToServer(new OpenMountPacket());
        }
    }
}
