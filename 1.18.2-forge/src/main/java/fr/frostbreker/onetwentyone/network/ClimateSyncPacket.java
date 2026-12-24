package fr.frostbreker.onetwentyone.network;

import fr.frostbreker.onetwentyone.spring.Climate;
import fr.frostbreker.onetwentyone.spring.ClimateAnimal;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** The look of a pig, a cow or a chicken. */
public record ClimateSyncPacket(int animal, Climate climate) {
    public static void encode(ClimateSyncPacket packet, FriendlyByteBuf buf) {
        buf.writeVarInt(packet.animal);
        buf.writeEnum(packet.climate);
    }

    public static ClimateSyncPacket decode(FriendlyByteBuf buf) {
        return new ClimateSyncPacket(buf.readVarInt(), buf.readEnum(Climate.class));
    }

    public static void handle(ClimateSyncPacket packet, Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> Client.apply(packet)));
        context.get().setPacketHandled(true);
    }

    private static final class Client {
        private static void apply(ClimateSyncPacket packet) {
            if (Minecraft.getInstance().level != null && Minecraft.getInstance().level.getEntity(packet.animal) instanceof ClimateAnimal animal) {
                animal.onetwentyone$setClimate(packet.climate);
            }
        }
    }
}
