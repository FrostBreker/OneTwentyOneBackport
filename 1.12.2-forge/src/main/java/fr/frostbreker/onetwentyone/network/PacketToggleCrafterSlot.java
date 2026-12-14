package fr.frostbreker.onetwentyone.network;

import fr.frostbreker.onetwentyone.gui.ContainerCrafter;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class PacketToggleCrafterSlot implements IMessage {
    private int slot;

    public PacketToggleCrafterSlot() {}

    public PacketToggleCrafterSlot(int slot) { this.slot = slot; }

    @Override public void fromBytes(ByteBuf buf) { this.slot = buf.readByte(); }
    @Override public void toBytes(ByteBuf buf) { buf.writeByte(this.slot); }

    public static class Handler implements IMessageHandler<PacketToggleCrafterSlot, IMessage> {
        @Override
        public IMessage onMessage(PacketToggleCrafterSlot message, MessageContext ctx) {
            EntityPlayerMP player = ctx.getServerHandler().player;
            player.getServerWorld().addScheduledTask(() -> {
                if (player.openContainer instanceof ContainerCrafter) {
                    ((ContainerCrafter) player.openContainer).toggleSlot(message.slot);
                }
            });
            return null;
        }
    }
}
