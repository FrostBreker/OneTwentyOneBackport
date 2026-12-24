package fr.frostbreker.onetwentyone.network;

import fr.frostbreker.onetwentyone.wolf.WolfExtras;
import fr.frostbreker.onetwentyone.wolf.WolfVariant;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** The coat and the armor of a wolf. */
public record WolfSyncPacket(int wolf, WolfVariant variant, ItemStack armor) {
    public static void encode(WolfSyncPacket packet, FriendlyByteBuf buf) {
        buf.writeVarInt(packet.wolf);
        buf.writeEnum(packet.variant);
        buf.writeItem(packet.armor);
    }

    public static WolfSyncPacket decode(FriendlyByteBuf buf) {
        return new WolfSyncPacket(buf.readVarInt(), buf.readEnum(WolfVariant.class), buf.readItem());
    }

    public static void handle(WolfSyncPacket packet, Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> Client.apply(packet)));
        context.get().setPacketHandled(true);
    }

    private static final class Client {
        private static void apply(WolfSyncPacket packet) {
            if (Minecraft.getInstance().level != null && Minecraft.getInstance().level.getEntity(packet.wolf) instanceof Wolf wolf) {
                WolfExtras extras = (WolfExtras) wolf;
                extras.onetwentyone$setVariant(packet.variant);
                extras.onetwentyone$setArmor(packet.armor);
            }
        }
    }
}
