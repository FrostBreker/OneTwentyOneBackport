package fr.frostbreker.onetwentyone.bundle;

import com.github.bsideup.jabel.Desugar;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.inventory.container.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.fml.network.NetworkEvent;

import java.util.function.Supplier;

/** The item of a bundle that the player has chosen with the wheel. */
@Desugar
public record BundleChoicePacket(int slot, int index) {
    public void encode(PacketBuffer buffer) {
        buffer.writeVarInt(this.slot);
        buffer.writeVarInt(this.index);
    }

    public static BundleChoicePacket decode(PacketBuffer buffer) {
        return new BundleChoicePacket(buffer.readVarInt(), buffer.readVarInt());
    }

    public void handle(Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> {
            ServerPlayerEntity player = context.get().getSender();
            if (player == null) {
                return;
            }
            Container menu = player.containerMenu;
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
