package fr.frostbreker.onetwentyone.network;

import fr.frostbreker.onetwentyone.event.ModEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record WolfArmorSyncPacket(int wolfId, ItemStack armor) {

    public static void encode(WolfArmorSyncPacket msg, FriendlyByteBuf buf) {
        buf.writeVarInt(msg.wolfId);
        buf.writeItem(msg.armor);
    }

    public static WolfArmorSyncPacket decode(FriendlyByteBuf buf) {
        return new WolfArmorSyncPacket(buf.readVarInt(), buf.readItem());
    }

    public static void handle(WolfArmorSyncPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> handleClient(msg)));
        ctx.get().setPacketHandled(true);
    }

    private static void handleClient(WolfArmorSyncPacket msg) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return;
        }
        Entity entity = mc.level.getEntity(msg.wolfId);
        if (entity instanceof Wolf wolf) {
            if (msg.armor.isEmpty()) {
                wolf.getPersistentData().remove(ModEvents.WOLF_ARMOR_TAG);
            } else {
                wolf.getPersistentData().put(ModEvents.WOLF_ARMOR_TAG, msg.armor.save(new CompoundTag()));
            }
        }
    }
}
