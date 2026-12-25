package fr.frostbreker.onetwentyone.mounts.spear;

import com.github.bsideup.jabel.Desugar;
import fr.frostbreker.onetwentyone.mounts.client.SpearClient;
import net.minecraft.network.PacketBuffer;

/** The charge of an entity touched something: its arm shakes and its spear is heard. */
@Desugar
public record SpearHitPacket(int bearer) {
    public static void encode(SpearHitPacket packet, PacketBuffer buf) {
        buf.writeVarInt(packet.bearer);
    }

    public static SpearHitPacket decode(PacketBuffer buf) {
        return new SpearHitPacket(buf.readVarInt());
    }

    public static void handle(SpearHitPacket packet) {
        SpearClient.onHit(packet.bearer);
    }
}
