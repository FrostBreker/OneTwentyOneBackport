package fr.frostbreker.onetwentyone.network;

import com.github.bsideup.jabel.Desugar;
import fr.frostbreker.onetwentyone.common.entity.Extras;
import fr.frostbreker.onetwentyone.spring.Climate;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.network.PacketBuffer;

/** The look of a pig, a cow or a chicken. */
@Desugar
public record ClimateSyncPacket(int animal, Climate climate) {
    public static void encode(ClimateSyncPacket packet, PacketBuffer buf) {
        buf.writeVarInt(packet.animal);
        buf.writeEnumValue(packet.climate);
    }

    public static ClimateSyncPacket decode(PacketBuffer buf) {
        return new ClimateSyncPacket(buf.readVarInt(), buf.readEnumValue(Climate.class));
    }

    public static void handle(ClimateSyncPacket packet) {
        Client.apply(packet);
    }

    private static final class Client {
        private static void apply(ClimateSyncPacket packet) {
            if (Minecraft.getMinecraft().world != null && Minecraft.getMinecraft().world.getEntityByID(packet.animal) instanceof EntityAnimal animal) {
                Extras.of(animal).climate = packet.climate;
            }
        }
    }
}
