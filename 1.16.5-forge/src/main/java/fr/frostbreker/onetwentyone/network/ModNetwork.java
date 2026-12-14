package fr.frostbreker.onetwentyone.network;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import net.minecraft.entity.passive.WolfEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.network.NetworkDirection;
import net.minecraftforge.fml.network.NetworkRegistry;
import net.minecraftforge.fml.network.PacketDistributor;
import net.minecraftforge.fml.network.simple.SimpleChannel;

import java.util.Optional;

public final class ModNetwork {
    private static final String PROTOCOL_VERSION = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(OneTwentyOneMod.MOD_ID, "main"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals);

    private static int packetId = 0;

    private ModNetwork() {
    }

    public static void register() {
        CHANNEL.registerMessage(packetId++, WolfArmorSyncPacket.class,
                WolfArmorSyncPacket::encode,
                WolfArmorSyncPacket::decode,
                WolfArmorSyncPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT));
    }

    public static void syncWolfArmorToTracking(WolfEntity wolf, ItemStack armor) {
        CHANNEL.send(PacketDistributor.TRACKING_ENTITY.with(() -> wolf), new WolfArmorSyncPacket(wolf.getId(), armor));
    }

    public static void syncWolfArmorToPlayer(ServerPlayerEntity player, WolfEntity wolf, ItemStack armor) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new WolfArmorSyncPacket(wolf.getId(), armor));
    }
}
