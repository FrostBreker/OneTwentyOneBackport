package fr.frostbreker.onetwentyone.mounts.spear;

import com.github.bsideup.jabel.Desugar;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.fml.network.NetworkEvent;

import java.util.function.Supplier;

/** The player clicked with a spear. */
@Desugar
public record SpearStabPacket() {
    public static void encode(SpearStabPacket packet, PacketBuffer buf) {
    }

    public static SpearStabPacket decode(PacketBuffer buf) {
        return new SpearStabPacket();
    }

    public static void handle(SpearStabPacket packet, Supplier<NetworkEvent.Context> context) {
        ServerPlayerEntity player = context.get().getSender();
        context.get().enqueueWork(() -> {
            if (player != null) {
                SpearCombat.stab(player);
            }
        });
        context.get().setPacketHandled(true);
    }
}
