package fr.frostbreker.onetwentyone.network;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;

public final class ModNetwork {
    public static final SimpleNetworkWrapper CHANNEL = NetworkRegistry.INSTANCE.newSimpleChannel(OneTwentyOneMod.MOD_ID);

    private ModNetwork() {}

    public static void register() {
        CHANNEL.registerMessage(PacketToggleCrafterSlot.Handler.class, PacketToggleCrafterSlot.class, 0, Side.SERVER);
    }
}
