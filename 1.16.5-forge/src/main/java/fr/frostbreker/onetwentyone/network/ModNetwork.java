package fr.frostbreker.onetwentyone.network;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.bundle.BundleChoicePacket;
import fr.frostbreker.onetwentyone.locator.WaypointPacket;
import fr.frostbreker.onetwentyone.mounts.spear.SpearHitPacket;
import fr.frostbreker.onetwentyone.mounts.spear.SpearStabPacket;
import fr.frostbreker.onetwentyone.trial.TrialEvents;
import fr.frostbreker.onetwentyone.wind.WindBurstPacket;
import net.minecraft.entity.player.ServerPlayerEntity;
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
        CHANNEL.registerMessage(packetId++, WolfSyncPacket.class,
                WolfSyncPacket::encode,
                WolfSyncPacket::decode,
                WolfSyncPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(packetId++, WindBurstPacket.class,
                WindBurstPacket::encode,
                WindBurstPacket::decode,
                WindBurstPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(packetId++, TrialEvents.class,
                TrialEvents::encode,
                TrialEvents::decode,
                TrialEvents::handle,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(packetId++, ClimateSyncPacket.class,
                ClimateSyncPacket::encode,
                ClimateSyncPacket::decode,
                ClimateSyncPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(packetId++, BoatLeashPacket.class,
                BoatLeashPacket::encode,
                BoatLeashPacket::decode,
                BoatLeashPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(packetId++, WaypointPacket.class,
                WaypointPacket::encode,
                WaypointPacket::decode,
                WaypointPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(packetId++, SpearHitPacket.class,
                SpearHitPacket::encode,
                SpearHitPacket::decode,
                SpearHitPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(packetId++, SpearStabPacket.class,
                SpearStabPacket::encode,
                SpearStabPacket::decode,
                SpearStabPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(packetId++, BundleChoicePacket.class,
                BundleChoicePacket::encode,
                BundleChoicePacket::decode,
                BundleChoicePacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(packetId++, OpenMountPacket.class,
                OpenMountPacket::encode,
                OpenMountPacket::decode,
                OpenMountPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_SERVER));
    }

    public static void sendTo(ServerPlayerEntity player, Object packet) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), packet);
    }
}
