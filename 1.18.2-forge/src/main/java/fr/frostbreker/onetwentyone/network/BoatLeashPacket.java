package fr.frostbreker.onetwentyone.network;

import fr.frostbreker.onetwentyone.leash.LeashedBoat;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Which entity holds the leash of a boat. */
public record BoatLeashPacket(int boat, int holder) {
    public static final int NOBODY = -1;

    public static void encode(BoatLeashPacket packet, FriendlyByteBuf buf) {
        buf.writeInt(packet.boat);
        buf.writeInt(packet.holder);
    }

    public static BoatLeashPacket decode(FriendlyByteBuf buf) {
        return new BoatLeashPacket(buf.readInt(), buf.readInt());
    }

    public static void handle(BoatLeashPacket packet, Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> Client.apply(packet)));
        context.get().setPacketHandled(true);
    }

    private static final class Client {
        private static void apply(BoatLeashPacket packet) {
            if (Minecraft.getInstance().level != null && Minecraft.getInstance().level.getEntity(packet.boat) instanceof LeashedBoat boat) {
                boat.onetwentyone$setHolderId(packet.holder);
            }
        }
    }
}
