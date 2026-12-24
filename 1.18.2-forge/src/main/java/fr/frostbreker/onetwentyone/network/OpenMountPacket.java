package fr.frostbreker.onetwentyone.network;

import fr.frostbreker.onetwentyone.garden.PaleOakChestBoat;
import fr.frostbreker.onetwentyone.mounts.nautilus.AbstractNautilus;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** The inventory key while riding. This version of the game only sends it for horses. */
public record OpenMountPacket() {
    public void encode(FriendlyByteBuf buffer) {
    }

    public static OpenMountPacket decode(FriendlyByteBuf buffer) {
        return new OpenMountPacket();
    }

    public static boolean hasInventory(Entity mount) {
        return mount instanceof PaleOakChestBoat || mount instanceof AbstractNautilus;
    }

    public void handle(Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> {
            ServerPlayer player = context.get().getSender();
            if (player != null && player.getVehicle() instanceof PaleOakChestBoat boat) {
                player.openMenu(boat);
            } else if (player != null && player.getVehicle() instanceof AbstractNautilus nautilus) {
                nautilus.openCustomInventoryScreen(player);
            }
        });
        context.get().setPacketHandled(true);
    }
}
