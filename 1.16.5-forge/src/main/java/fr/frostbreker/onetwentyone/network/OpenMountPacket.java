package fr.frostbreker.onetwentyone.network;

import com.github.bsideup.jabel.Desugar;
import fr.frostbreker.onetwentyone.garden.PaleOakChestBoat;
import fr.frostbreker.onetwentyone.mounts.nautilus.AbstractNautilus;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.fml.network.NetworkEvent;

import java.util.function.Supplier;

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

    public void handle(Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> {
            ServerPlayerEntity player = context.get().getSender();
            if (player != null && player.getVehicle() instanceof PaleOakChestBoat boat) {
                player.openMenu(boat);
            } else if (player != null && player.getVehicle() instanceof AbstractNautilus nautilus) {
                nautilus.openCustomInventoryScreen(player);
            }
        });
        context.get().setPacketHandled(true);
    }
}
