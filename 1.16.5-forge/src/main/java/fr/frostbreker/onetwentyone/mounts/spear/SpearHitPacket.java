package fr.frostbreker.onetwentyone.mounts.spear;

import com.github.bsideup.jabel.Desugar;
import fr.frostbreker.onetwentyone.mounts.client.SpearClient;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.network.NetworkEvent;

import java.util.function.Supplier;

/** The charge of an entity touched something: its arm shakes and its spear is heard. */
@Desugar
public record SpearHitPacket(int bearer) {
    public static void encode(SpearHitPacket packet, PacketBuffer buf) {
        buf.writeVarInt(packet.bearer);
    }

    public static SpearHitPacket decode(PacketBuffer buf) {
        return new SpearHitPacket(buf.readVarInt());
    }

    public static void handle(SpearHitPacket packet, Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> SpearClient.onHit(packet.bearer)));
        context.get().setPacketHandled(true);
    }
}
