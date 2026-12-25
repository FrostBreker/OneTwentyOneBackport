package fr.frostbreker.onetwentyone.network;

import com.github.bsideup.jabel.Desugar;
import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.bundle.BundleChoicePacket;
import fr.frostbreker.onetwentyone.bundle.BundleClickPacket;
import fr.frostbreker.onetwentyone.common.compat.ParticleType;
import fr.frostbreker.onetwentyone.locator.WaypointPacket;
import fr.frostbreker.onetwentyone.mounts.spear.SpearHitPacket;
import fr.frostbreker.onetwentyone.mounts.spear.SpearStabPacket;
import fr.frostbreker.onetwentyone.trial.TrialEvents;
import fr.frostbreker.onetwentyone.wind.WindBurstPacket;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.PacketBuffer;
import net.minecraft.world.WorldServer;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;

/** Packets of the mod: particles, and small per-entity values that the client needs. */
public final class ModNetwork {
    private static final SimpleNetworkWrapper CHANNEL = NetworkRegistry.INSTANCE.newSimpleChannel(OneTwentyOneMod.MOD_ID);
    private static final List<Kind<?>> KINDS = new ArrayList<>();

    private ModNetwork() {
    }

    public static void register() {
        CHANNEL.registerMessage(ParticleHandler.class, ParticleMessage.class, 0, Side.CLIENT);
        CHANNEL.registerMessage(EntityValueHandler.class, EntityValueMessage.class, 1, Side.CLIENT);
        CHANNEL.registerMessage(ToClient.Handler.class, ToClient.class, 2, Side.CLIENT);
        CHANNEL.registerMessage(ToServer.Handler.class, ToServer.class, 3, Side.SERVER);
        toClient(WolfSyncPacket.class, WolfSyncPacket::encode, WolfSyncPacket::decode, WolfSyncPacket::handle);
        toClient(WindBurstPacket.class, WindBurstPacket::encode, WindBurstPacket::decode, WindBurstPacket::handle);
        toClient(TrialEvents.class, TrialEvents::encode, TrialEvents::decode, TrialEvents::handle);
        toClient(ClimateSyncPacket.class, ClimateSyncPacket::encode, ClimateSyncPacket::decode, ClimateSyncPacket::handle);
        toClient(BoatLeashPacket.class, BoatLeashPacket::encode, BoatLeashPacket::decode, BoatLeashPacket::handle);
        toClient(WaypointPacket.class, WaypointPacket::encode, WaypointPacket::decode, WaypointPacket::handle);
        toClient(SpearHitPacket.class, SpearHitPacket::encode, SpearHitPacket::decode, SpearHitPacket::handle);
        toServer(SpearStabPacket.class, SpearStabPacket::encode, SpearStabPacket::decode, SpearStabPacket::handle);
        toServer(BundleClickPacket.class, BundleClickPacket::encode, BundleClickPacket::decode, BundleClickPacket::handle);
        toServer(OpenBoatPacket.class, OpenBoatPacket::encode, OpenBoatPacket::decode, OpenBoatPacket::handle);
        toServer(BundleChoicePacket.class, BundleChoicePacket::encode, BundleChoicePacket::decode, BundleChoicePacket::handle);
        toServer(OpenMountPacket.class, OpenMountPacket::encode, OpenMountPacket::decode, OpenMountPacket::handle);
    }

    private static <T> void toClient(Class<T> type, BiConsumer<T, PacketBuffer> writer, Function<PacketBuffer, T> reader, Consumer<T> handler) {
        KINDS.add(new Kind<>(type, true, writer, reader, (packet, player) -> handler.accept(packet)));
    }

    private static <T> void toServer(Class<T> type, BiConsumer<T, PacketBuffer> writer, Function<PacketBuffer, T> reader, BiConsumer<T, EntityPlayerMP> handler) {
        KINDS.add(new Kind<>(type, false, writer, reader, handler));
    }

    public static void sendTo(EntityPlayerMP player, Object packet) {
        CHANNEL.sendTo(new ToClient(packet), player);
    }

    /** Sends a packet to the players who see the entity, without the entity itself. */
    public static void sendToTracking(Entity entity, Object packet) {
        CHANNEL.sendToAllTracking(new ToClient(packet), entity);
    }

    public static void sendToTrackingAndSelf(Entity entity, Object packet) {
        sendToTracking(entity, packet);
        if (entity instanceof EntityPlayerMP player) {
            sendTo(player, packet);
        }
    }

    public static void sendToServer(Object packet) {
        CHANNEL.sendToServer(new ToServer(packet));
    }

    /** One kind of packet: how it is written, read and obeyed. */
    @Desugar
    private record Kind<T>(Class<T> type, boolean isForClient, BiConsumer<T, PacketBuffer> writer, Function<PacketBuffer, T> reader, BiConsumer<T, EntityPlayerMP> handler) {
        private void write(Object packet, PacketBuffer buf) {
            this.writer.accept(this.type.cast(packet), buf);
        }

        private void handle(Object packet, @Nullable EntityPlayerMP player) {
            this.handler.accept(this.type.cast(packet), player);
        }
    }

    /** Carries any packet of the list: Forge wants one class with an empty constructor for each direction. */
    private abstract static class Envelope implements IMessage {
        private final boolean isForClient;
        private @Nullable Object packet;

        Envelope(boolean isForClient, @Nullable Object packet) {
            this.isForClient = isForClient;
            this.packet = packet;
        }

        private Kind<?> kind() {
            for (Kind<?> kind : KINDS) {
                if (kind.type.isInstance(this.packet) && kind.isForClient == this.isForClient) {
                    return kind;
                }
            }
            throw new IllegalStateException("Unknown packet " + this.packet);
        }

        @Override
        public void toBytes(ByteBuf buf) {
            Kind<?> kind = this.kind();
            buf.writeByte(KINDS.indexOf(kind));
            kind.write(this.packet, new PacketBuffer(buf));
        }

        @Override
        public void fromBytes(ByteBuf buf) {
            int index = buf.readUnsignedByte();
            if (index < KINDS.size() && KINDS.get(index).isForClient == this.isForClient) {
                this.packet = KINDS.get(index).reader.apply(new PacketBuffer(buf));
            }
        }

        void handle(@Nullable EntityPlayerMP player) {
            if (this.packet != null) {
                this.kind().handle(this.packet, player);
            }
        }
    }

    public static final class ToClient extends Envelope {
        public ToClient() {
            this(null);
        }

        private ToClient(@Nullable Object packet) {
            super(true, packet);
        }

        public static final class Handler implements IMessageHandler<ToClient, IMessage> {
            @Override
            public @Nullable IMessage onMessage(ToClient message, MessageContext context) {
                OneTwentyOneMod.proxy.runOnClient(() -> message.handle(null));
                return null;
            }
        }
    }

    public static final class ToServer extends Envelope {
        public ToServer() {
            this(null);
        }

        private ToServer(@Nullable Object packet) {
            super(false, packet);
        }

        public static final class Handler implements IMessageHandler<ToServer, IMessage> {
            @Override
            public @Nullable IMessage onMessage(ToServer message, MessageContext context) {
                EntityPlayerMP player = context.getServerHandler().player;
                player.getServerWorld().addScheduledTask(() -> message.handle(player));
                return null;
            }
        }
    }

    public static void sendParticles(WorldServer level, ParticleType type, double x, double y, double z, int count, double dx, double dy, double dz,
                                     double speed) {
        ParticleMessage message = new ParticleMessage();
        message.type = type;
        message.values = new double[]{x, y, z, dx, dy, dz, speed};
        message.count = count;
        CHANNEL.sendToAllAround(message, new NetworkRegistry.TargetPoint(level.provider.getDimension(), x, y, z, 48.0D));
    }

    /** Sends a value of an entity to the players that see it. */
    public static void sendValue(Entity entity, String key, int value) {
        CHANNEL.sendToAllTracking(new EntityValueMessage(entity.getEntityId(), key, value), entity);
        if (entity instanceof EntityPlayerMP player) {
            CHANNEL.sendTo(new EntityValueMessage(entity.getEntityId(), key, value), player);
        }
    }

    public static void sendValue(Entity entity, String key, int value, EntityPlayerMP player) {
        CHANNEL.sendTo(new EntityValueMessage(entity.getEntityId(), key, value), player);
    }

    public static final class ParticleMessage implements IMessage {
        private ParticleType type;
        private double[] values = new double[7];
        private int count;

        @Override
        public void fromBytes(ByteBuf buf) {
            ParticleType base = ParticleType.byIndex(buf.readShort());
            float[] args = new float[buf.readByte()];
            for (int i = 0; i < args.length; i++) {
                args[i] = buf.readFloat();
            }
            this.type = base.with(args);
            for (int i = 0; i < this.values.length; i++) {
                this.values[i] = buf.readDouble();
            }
            this.count = buf.readInt();
        }

        @Override
        public void toBytes(ByteBuf buf) {
            buf.writeShort(this.type.index);
            buf.writeByte(this.type.args.length);
            for (float arg : this.type.args) {
                buf.writeFloat(arg);
            }
            for (double value : this.values) {
                buf.writeDouble(value);
            }
            buf.writeInt(this.count);
        }
    }

    public static final class ParticleHandler implements IMessageHandler<ParticleMessage, IMessage> {
        @Override
        public IMessage onMessage(ParticleMessage message, MessageContext context) {
            OneTwentyOneMod.proxy.runOnClient(() -> {
                java.util.Random random = new java.util.Random();
                double[] v = message.values;
                if (message.count == 0) {
                    OneTwentyOneMod.proxy.spawnParticle(message.type, v[0], v[1], v[2], v[3] * v[6], v[4] * v[6], v[5] * v[6]);
                }
                for (int i = 0; i < message.count; i++) {
                    OneTwentyOneMod.proxy.spawnParticle(message.type, v[0] + random.nextGaussian() * v[3], v[1] + random.nextGaussian() * v[4],
                            v[2] + random.nextGaussian() * v[5], random.nextGaussian() * v[6], random.nextGaussian() * v[6], random.nextGaussian() * v[6]);
                }
            });
            return null;
        }
    }

    public static final class EntityValueMessage implements IMessage {
        private int entity;
        private String key;
        private int value;

        public EntityValueMessage() {
        }

        private EntityValueMessage(int entity, String key, int value) {
            this.entity = entity;
            this.key = key;
            this.value = value;
        }

        @Override
        public void fromBytes(ByteBuf buf) {
            this.entity = buf.readInt();
            this.key = net.minecraftforge.fml.common.network.ByteBufUtils.readUTF8String(buf);
            this.value = buf.readInt();
        }

        @Override
        public void toBytes(ByteBuf buf) {
            buf.writeInt(this.entity);
            net.minecraftforge.fml.common.network.ByteBufUtils.writeUTF8String(buf, this.key);
            buf.writeInt(this.value);
        }
    }

    public static final class EntityValueHandler implements IMessageHandler<EntityValueMessage, IMessage> {
        @Override
        public IMessage onMessage(EntityValueMessage message, MessageContext context) {
            OneTwentyOneMod.proxy.runOnClient(() -> OneTwentyOneMod.proxy.setEntityValue(message.entity, message.key, message.value));
            return null;
        }
    }
}
