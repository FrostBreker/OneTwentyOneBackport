package fr.frostbreker.onetwentyone.network;

import com.github.bsideup.jabel.Desugar;
import fr.frostbreker.onetwentyone.wolf.WolfExtras;
import fr.frostbreker.onetwentyone.wolf.WolfVariant;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.passive.WolfEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.network.NetworkEvent;

import java.util.function.Supplier;

/** The coat and the armor of a wolf. */
@Desugar
public record WolfSyncPacket(int wolf, WolfVariant variant, ItemStack armor) {
    public static void encode(WolfSyncPacket packet, PacketBuffer buf) {
        buf.writeVarInt(packet.wolf);
        buf.writeEnum(packet.variant);
        buf.writeItem(packet.armor);
    }

    public static WolfSyncPacket decode(PacketBuffer buf) {
        return new WolfSyncPacket(buf.readVarInt(), buf.readEnum(WolfVariant.class), buf.readItem());
    }

    public static void handle(WolfSyncPacket packet, Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> Client.apply(packet)));
        context.get().setPacketHandled(true);
    }

    private static final class Client {
        private static void apply(WolfSyncPacket packet) {
            if (Minecraft.getInstance().level != null && Minecraft.getInstance().level.getEntity(packet.wolf) instanceof WolfEntity wolf) {
                WolfExtras extras = (WolfExtras) wolf;
                extras.onetwentyone$setVariant(packet.variant);
                extras.onetwentyone$setArmor(packet.armor);
            }
        }
    }
}
