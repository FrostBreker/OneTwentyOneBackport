package fr.frostbreker.onetwentyone.locator;

import fr.frostbreker.onetwentyone.locator.client.LocatorBarOverlay;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.List;
import java.util.function.Supplier;

/** Everything the locator bar of a player shows. */
public record WaypointPacket(List<Waypoint> waypoints) {
    public static void encode(WaypointPacket packet, FriendlyByteBuf buf) {
        buf.writeCollection(packet.waypoints, (out, waypoint) -> waypoint.write(out));
    }

    public static WaypointPacket decode(FriendlyByteBuf buf) {
        return new WaypointPacket(buf.readList(Waypoint::read));
    }

    public static void handle(WaypointPacket packet, Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> LocatorBarOverlay.setWaypoints(packet.waypoints)));
        context.get().setPacketHandled(true);
    }
}
