package fr.frostbreker.onetwentyone.locator;

import com.github.bsideup.jabel.Desugar;
import fr.frostbreker.onetwentyone.compat.Buffers;
import fr.frostbreker.onetwentyone.locator.client.LocatorBarOverlay;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.network.NetworkEvent;

import java.util.List;
import java.util.function.Supplier;

/** Everything the locator bar of a player shows. */
@Desugar
public record WaypointPacket(List<Waypoint> waypoints) {
    public static void encode(WaypointPacket packet, PacketBuffer buf) {
        Buffers.writeList(buf, packet.waypoints, (out, waypoint) -> waypoint.write(out));
    }

    public static WaypointPacket decode(PacketBuffer buf) {
        return new WaypointPacket(Buffers.readList(buf, Waypoint::read));
    }

    public static void handle(WaypointPacket packet, Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> LocatorBarOverlay.setWaypoints(packet.waypoints)));
        context.get().setPacketHandled(true);
    }
}
