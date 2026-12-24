package fr.frostbreker.onetwentyone.bundle;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.BundleItem;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** The item of a bundle that the player has chosen with the wheel. */
public record BundleChoicePacket(int slot, int index) {
    public void encode(FriendlyByteBuf buffer) {
        buffer.writeVarInt(this.slot);
        buffer.writeVarInt(this.index);
    }

    public static BundleChoicePacket decode(FriendlyByteBuf buffer) {
        return new BundleChoicePacket(buffer.readVarInt(), buffer.readVarInt());
    }

    public void handle(Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> {
            ServerPlayer player = context.get().getSender();
            if (player == null) {
                return;
            }
            AbstractContainerMenu menu = player.containerMenu;
            if (this.slot >= 0 && this.slot < menu.slots.size()) {
                ItemStack bundle = menu.getSlot(this.slot).getItem();
                if (bundle.getItem() instanceof BundleItem) {
                    BundleActions.choose(bundle, this.index);
                }
            }
        });
        context.get().setPacketHandled(true);
    }
}
