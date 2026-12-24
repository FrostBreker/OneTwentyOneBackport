package fr.frostbreker.onetwentyone.wind;

import fr.frostbreker.onetwentyone.init.ModParticles;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.function.Supplier;

/** A burst of wind on the client: gusts, its sound and the push of the player. */
public record WindBurstPacket(Vec3 center, float radius, Vec3 push, SoundEvent sound) {
    public static void encode(WindBurstPacket packet, FriendlyByteBuf buf) {
        write(buf, packet.center);
        buf.writeFloat(packet.radius);
        write(buf, packet.push);
        buf.writeRegistryIdUnsafe(ForgeRegistries.SOUND_EVENTS, packet.sound);
    }

    public static WindBurstPacket decode(FriendlyByteBuf buf) {
        return new WindBurstPacket(read(buf), buf.readFloat(), read(buf), buf.readRegistryIdUnsafe(ForgeRegistries.SOUND_EVENTS));
    }

    private static void write(FriendlyByteBuf buf, Vec3 vec) {
        buf.writeDouble(vec.x).writeDouble(vec.y).writeDouble(vec.z);
    }

    private static Vec3 read(FriendlyByteBuf buf) {
        return new Vec3(buf.readDouble(), buf.readDouble(), buf.readDouble());
    }

    public static void handle(WindBurstPacket packet, Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> Client.show(packet)));
        context.get().setPacketHandled(true);
    }

    private static final class Client {
        private static void show(WindBurstPacket packet) {
            Minecraft minecraft = Minecraft.getInstance();
            ClientLevel level = minecraft.level;
            if (level == null || minecraft.player == null) {
                return;
            }
            Vec3 at = packet.center;
            level.playLocalSound(at.x, at.y, at.z, packet.sound, SoundSource.BLOCKS, 4.0F,
                    (1.0F + (level.random.nextFloat() - level.random.nextFloat()) * 0.2F) * 0.7F, false);
            level.addParticle(packet.radius >= 2.0F ? ModParticles.GUST_EMITTER_LARGE.get() : ModParticles.GUST_EMITTER_SMALL.get(),
                    at.x, at.y, at.z, 1.0D, 0.0D, 0.0D);
            minecraft.player.setDeltaMovement(minecraft.player.getDeltaMovement().add(packet.push));
        }
    }
}
