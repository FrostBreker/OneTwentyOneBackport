package fr.frostbreker.onetwentyone.network;

import com.github.bsideup.jabel.Desugar;
import fr.frostbreker.onetwentyone.common.entity.Extras;
import fr.frostbreker.onetwentyone.wolf.WolfVariant;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.fml.common.network.ByteBufUtils;

/** The coat and the armor of a wolf. */
@Desugar
public record WolfSyncPacket(int wolf, WolfVariant variant, ItemStack armor) {
    public static void encode(WolfSyncPacket packet, PacketBuffer buf) {
        buf.writeVarInt(packet.wolf);
        buf.writeEnumValue(packet.variant);
        buf.writeItemStack(packet.armor);
    }

    public static WolfSyncPacket decode(PacketBuffer buf) {
        return new WolfSyncPacket(buf.readVarInt(), buf.readEnumValue(WolfVariant.class), ByteBufUtils.readItemStack(buf));
    }

    public static void handle(WolfSyncPacket packet) {
        Client.apply(packet);
    }

    private static final class Client {
        private static void apply(WolfSyncPacket packet) {
            if (Minecraft.getMinecraft().world != null && Minecraft.getMinecraft().world.getEntityByID(packet.wolf) instanceof EntityWolf wolf) {
                Extras extras = Extras.of(wolf);
                extras.coat = packet.variant;
                extras.wolfArmor = packet.armor;
            }
        }
    }
}
