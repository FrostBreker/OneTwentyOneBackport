package fr.frostbreker.onetwentyone.bundle;

import com.github.bsideup.jabel.Desugar;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.Container;
import net.minecraft.network.PacketBuffer;

/** A click with a bundle in a menu, which the game itself would take for an exchange. */
@Desugar
public record BundleClickPacket(int window, int slot, boolean right) {
    public void encode(PacketBuffer buffer) {
        buffer.writeByte(this.window);
        buffer.writeVarInt(this.slot);
        buffer.writeBoolean(this.right);
    }

    public static BundleClickPacket decode(PacketBuffer buffer) {
        return new BundleClickPacket(buffer.readUnsignedByte(), buffer.readVarInt(), buffer.readBoolean());
    }

    public void handle(EntityPlayerMP player) {
        Container menu = player.openContainer;
        player.markPlayerActive();
        if (menu.windowId == this.window && menu.getCanCraft(player) && !player.isSpectator() && this.slot >= 0 && this.slot < menu.inventorySlots.size()) {
            BundleActions.click(menu.getSlot(this.slot), this.right, player);
            menu.detectAndSendChanges();
            player.updateHeldItem();
        }
    }
}
