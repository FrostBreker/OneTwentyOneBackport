package fr.frostbreker.onetwentyone.wind;

import com.github.bsideup.jabel.Desugar;
import fr.frostbreker.onetwentyone.common.compat.C;
import fr.frostbreker.onetwentyone.init.ModParticles;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.Vec3d;

/** A burst of wind on the client: gusts, its sound and the push of the player. */
@Desugar
public record WindBurstPacket(Vec3d center, float radius, Vec3d push, SoundEvent sound) {
    public static void encode(WindBurstPacket packet, PacketBuffer buf) {
        write(buf, packet.center);
        buf.writeFloat(packet.radius);
        write(buf, packet.push);
        buf.writeVarInt(SoundEvent.REGISTRY.getIDForObject(packet.sound));
    }

    public static WindBurstPacket decode(PacketBuffer buf) {
        return new WindBurstPacket(read(buf), buf.readFloat(), read(buf), SoundEvent.REGISTRY.getObjectById(buf.readVarInt()));
    }

    private static void write(PacketBuffer buf, Vec3d vec) {
        buf.writeDouble(vec.x);
        buf.writeDouble(vec.y);
        buf.writeDouble(vec.z);
    }

    private static Vec3d read(PacketBuffer buf) {
        return new Vec3d(buf.readDouble(), buf.readDouble(), buf.readDouble());
    }

    public static void handle(WindBurstPacket packet) {
        Client.show(packet);
    }

    private static final class Client {
        private static void show(WindBurstPacket packet) {
            Minecraft minecraft = Minecraft.getMinecraft();
            WorldClient level = minecraft.world;
            if (level == null || minecraft.player == null) {
                return;
            }
            Vec3d at = packet.center;
            level.playSound(at.x, at.y, at.z, packet.sound, SoundCategory.BLOCKS, 4.0F,
                    (1.0F + (level.rand.nextFloat() - level.rand.nextFloat()) * 0.2F) * 0.7F, false);
            C.addParticle(level, packet.radius >= 2.0F ? ModParticles.GUST_EMITTER_LARGE.get() : ModParticles.GUST_EMITTER_SMALL.get(),
                    at.x, at.y, at.z, 1.0D, 0.0D, 0.0D);
            C.setDeltaMovement(minecraft.player, C.getDeltaMovement(minecraft.player).add(packet.push));
        }
    }
}
