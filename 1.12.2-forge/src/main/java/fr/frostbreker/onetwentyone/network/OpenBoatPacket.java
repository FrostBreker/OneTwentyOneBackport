package fr.frostbreker.onetwentyone.network;

import com.github.bsideup.jabel.Desugar;
import fr.frostbreker.onetwentyone.garden.PaleOakChestBoat;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.PacketBuffer;

/** The player who rides a boat with a chest asks for the chest instead of the own inventory. */
@Desugar
public record OpenBoatPacket() {
    public void encode(PacketBuffer buffer) {
    }

    public static OpenBoatPacket decode(PacketBuffer buffer) {
        return new OpenBoatPacket();
    }

    public void handle(EntityPlayerMP player) {
        if (player.getRidingEntity() instanceof PaleOakChestBoat boat) {
            boat.openChest(player);
        }
    }
}
