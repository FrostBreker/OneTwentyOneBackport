package fr.frostbreker.onetwentyone.network;

import com.github.bsideup.jabel.Desugar;
import fr.frostbreker.onetwentyone.garden.PaleOakChestBoat;
import fr.frostbreker.onetwentyone.mounts.nautilus.AbstractNautilus;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.PacketBuffer;

/** The inventory key while riding. This version of the game only sends it for horses. */
@Desugar
public record OpenMountPacket() {
    public void encode(PacketBuffer buffer) {
    }

    public static OpenMountPacket decode(PacketBuffer buffer) {
        return new OpenMountPacket();
    }

    public static boolean hasInventory(Entity mount) {
        return mount instanceof PaleOakChestBoat || mount instanceof AbstractNautilus;
    }

    public void handle(EntityPlayerMP player) {
        if (player.getRidingEntity() instanceof PaleOakChestBoat boat) {
            player.displayGUIChest(boat);
        } else if (player.getRidingEntity() instanceof AbstractNautilus nautilus) {
            nautilus.openCustomInventoryScreen(player);
        }
    }
}
