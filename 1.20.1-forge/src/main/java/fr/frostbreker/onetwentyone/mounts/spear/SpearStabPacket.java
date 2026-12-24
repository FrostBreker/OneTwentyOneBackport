package fr.frostbreker.onetwentyone.mounts.spear;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** The player clicked with a spear. */
public record SpearStabPacket() {
    public static void encode(SpearStabPacket packet, FriendlyByteBuf buf) {
    }

    public static SpearStabPacket decode(FriendlyByteBuf buf) {
        return new SpearStabPacket();
    }

    public static void handle(SpearStabPacket packet, Supplier<NetworkEvent.Context> context) {
        ServerPlayer player = context.get().getSender();
        context.get().enqueueWork(() -> {
            if (player != null) {
                SpearCombat.stab(player);
            }
        });
        context.get().setPacketHandled(true);
    }
}
