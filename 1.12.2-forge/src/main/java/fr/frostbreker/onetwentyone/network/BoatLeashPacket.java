package fr.frostbreker.onetwentyone.network;

import com.github.bsideup.jabel.Desugar;
import fr.frostbreker.onetwentyone.common.entity.Extras;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.item.EntityBoat;
import net.minecraft.network.PacketBuffer;

/** Which entity holds the leash of a boat. */
@Desugar
public record BoatLeashPacket(int boat, int holder) {
    public static final int NOBODY = -1;

    public static void encode(BoatLeashPacket packet, PacketBuffer buf) {
        buf.writeInt(packet.boat);
        buf.writeInt(packet.holder);
    }

    public static BoatLeashPacket decode(PacketBuffer buf) {
        return new BoatLeashPacket(buf.readInt(), buf.readInt());
    }

    public static void handle(BoatLeashPacket packet) {
        Client.apply(packet);
    }

    private static final class Client {
        private static void apply(BoatLeashPacket packet) {
            if (Minecraft.getMinecraft().world != null && Minecraft.getMinecraft().world.getEntityByID(packet.boat) instanceof EntityBoat boat) {
                Extras.of(boat).setHolderId(packet.holder);
            }
        }
    }
}
