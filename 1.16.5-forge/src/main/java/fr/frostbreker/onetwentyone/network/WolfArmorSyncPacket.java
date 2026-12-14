package fr.frostbreker.onetwentyone.network;

import fr.frostbreker.onetwentyone.event.ModEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.passive.WolfEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.network.NetworkEvent;

import java.util.function.Supplier;

public final class WolfArmorSyncPacket {
    private final int wolfId;
    private final ItemStack armor;

    public WolfArmorSyncPacket(int wolfId, ItemStack armor) {
        this.wolfId = wolfId;
        this.armor = armor;
    }

    public static void encode(WolfArmorSyncPacket msg, PacketBuffer buf) {
        buf.writeVarInt(msg.wolfId);
        buf.writeItem(msg.armor);
    }

    public static WolfArmorSyncPacket decode(PacketBuffer buf) {
        return new WolfArmorSyncPacket(buf.readVarInt(), buf.readItem());
    }

    public static void handle(WolfArmorSyncPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> handleClient(msg)));
        ctx.get().setPacketHandled(true);
    }

    private static void handleClient(WolfArmorSyncPacket msg) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        Entity entity = mc.level.getEntity(msg.wolfId);
        if (entity instanceof WolfEntity) {
            if (msg.armor.isEmpty()) {
                entity.getPersistentData().remove(ModEvents.WOLF_ARMOR_TAG);
            } else {
                entity.getPersistentData().put(ModEvents.WOLF_ARMOR_TAG, msg.armor.save(new CompoundNBT()));
            }
        }
    }
}
