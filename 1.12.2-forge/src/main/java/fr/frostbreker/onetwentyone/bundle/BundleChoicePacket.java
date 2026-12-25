package fr.frostbreker.onetwentyone.bundle;

import com.github.bsideup.jabel.Desugar;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketBuffer;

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

    public void handle(EntityPlayerMP player) {
        Container menu = player.openContainer;
        if (this.slot >= 0 && this.slot < menu.inventorySlots.size()) {
            ItemStack bundle = menu.getSlot(this.slot).getStack();
            if (bundle.getItem() instanceof BundleItem) {
                BundleActions.choose(bundle, this.index);
            }
        }
    }
}
