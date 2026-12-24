package fr.frostbreker.onetwentyone.trial;

import fr.frostbreker.onetwentyone.block.VaultBlock;
import fr.frostbreker.onetwentyone.block.entity.VaultBlockEntity;
import fr.frostbreker.onetwentyone.init.ModParticles;
import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.network.ModNetwork;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** The particles and sounds that 1.21 sends as level events, with the same numbers. */
public record TrialEvents(int event, BlockPos pos, int data) {
    public static final int CRAFTER_CRAFT = 1049;
    public static final int CRAFTER_FAIL = 1050;
    public static final int WHITE_SMOKE = 2010;
    public static final int SMASH_ATTACK = 2013;
    public static final int SPAWN_MOB = 3011;
    public static final int SPAWN_MOB_AT = 3012;
    public static final int DETECT_PLAYER = 3013;
    public static final int EJECT_ITEM = 3014;
    public static final int VAULT_ACTIVATE = 3015;
    public static final int VAULT_DEACTIVATE = 3016;
    public static final int VAULT_EJECT_ITEM = 3017;
    public static final int DETECT_PLAYER_OMINOUS = 3019;
    public static final int BECOME_OMINOUS = 3020;
    public static final int SPAWN_ITEM = 3021;

    public static void send(ServerLevel level, int event, BlockPos pos, int data) {
        for (ServerPlayer player : level.players()) {
            if (player.distanceToSqr(Vec3.atCenterOf(pos)) < 4096.0D) {
                ModNetwork.sendTo(player, new TrialEvents(event, pos, data));
            }
        }
    }

    public static void encode(TrialEvents packet, FriendlyByteBuf buf) {
        buf.writeVarInt(packet.event);
        buf.writeBlockPos(packet.pos);
        buf.writeVarInt(packet.data);
    }

    public static TrialEvents decode(FriendlyByteBuf buf) {
        return new TrialEvents(buf.readVarInt(), buf.readBlockPos(), buf.readVarInt());
    }

    public static void handle(TrialEvents packet, Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> Client.show(packet)));
        context.get().setPacketHandled(true);
    }

    private static final class Client {
        private static void show(TrialEvents packet) {
            ClientLevel level = Minecraft.getInstance().level;
            if (level == null) {
                return;
            }
            BlockPos pos = packet.pos;
            RandomSource random = level.random;
            switch (packet.event) {
                case CRAFTER_CRAFT -> Later.playLocalSound(level, pos, ModSounds.CRAFTER_CRAFT.get(), SoundSource.BLOCKS, 1.0F, 1.0F, false);
                case CRAFTER_FAIL -> Later.playLocalSound(level, pos, ModSounds.CRAFTER_FAIL.get(), SoundSource.BLOCKS, 1.0F, 1.0F, false);
                case WHITE_SMOKE -> smoke(level, pos, Direction.from3DDataValue(packet.data));
                case SMASH_ATTACK -> smash(level, pos, packet.data);
                case SPAWN_MOB -> spawn(level, pos, packet.data);
                case SPAWN_MOB_AT -> {
                    sound(level, pos, ModSounds.TRIAL_SPAWNER_SPAWN_MOB.get(), 1.0F, true);
                    spawn(level, pos, packet.data);
                }
                case DETECT_PLAYER -> {
                    sound(level, pos, ModSounds.TRIAL_SPAWNER_DETECT_PLAYER.get(), 1.0F, true);
                    detect(level, pos, packet.data, ModParticles.TRIAL_SPAWNER_DETECTION.get());
                }
                case DETECT_PLAYER_OMINOUS -> {
                    sound(level, pos, ModSounds.TRIAL_SPAWNER_DETECT_PLAYER.get(), 1.0F, true);
                    detect(level, pos, packet.data, ModParticles.TRIAL_SPAWNER_DETECTION_OMINOUS.get());
                }
                case BECOME_OMINOUS -> {
                    sound(level, pos, ModSounds.TRIAL_SPAWNER_OMINOUS_ACTIVATE.get(), packet.data == 0 ? 0.3F : 1.0F, true);
                    detect(level, pos, 0, ModParticles.TRIAL_SPAWNER_DETECTION_OMINOUS.get());
                    for (int i = 0; i < 20; i++) {
                        Vec3 at = around(pos, random);
                        Vec3 speed = drift(random);
                        level.addParticle(ModParticles.TRIAL_OMEN.get(), at.x, at.y, at.z, speed.x, speed.y, speed.z);
                        level.addParticle(ParticleTypes.SOUL_FIRE_FLAME, at.x, at.y, at.z, speed.x, speed.y, speed.z);
                    }
                }
                case EJECT_ITEM -> {
                    sound(level, pos, ModSounds.TRIAL_SPAWNER_EJECT_ITEM.get(), 1.0F, true);
                    eject(level, pos);
                }
                case VAULT_EJECT_ITEM -> eject(level, pos);
                case VAULT_ACTIVATE -> {
                    if (level.getBlockEntity(pos) instanceof VaultBlockEntity vault) {
                        vault.showConnections(level, pos, level.getBlockState(pos).getValue(VaultBlock.FACING));
                        for (int i = 0; i < 20; i++) {
                            Vec3 at = VaultBlockEntity.insideCage(pos, random);
                            level.addParticle(ParticleTypes.SMOKE, at.x, at.y, at.z, 0.0D, 0.0D, 0.0D);
                            level.addParticle(smallFlame(packet.data), at.x, at.y, at.z, 0.0D, 0.0D, 0.0D);
                        }
                        sound(level, pos, ModSounds.VAULT_ACTIVATE.get(), 1.0F, true);
                    }
                }
                case VAULT_DEACTIVATE -> {
                    for (int i = 0; i < 20; i++) {
                        Vec3 speed = drift(random);
                        level.addParticle(smallFlame(packet.data), pos.getX() + 0.4D + random.nextDouble() * 0.2D, pos.getY() + 0.4D + random.nextDouble() * 0.2D,
                                pos.getZ() + 0.4D + random.nextDouble() * 0.2D, speed.x, speed.y, speed.z);
                    }
                    sound(level, pos, ModSounds.VAULT_DEACTIVATE.get(), 1.0F, true);
                }
                case SPAWN_ITEM -> {
                    sound(level, pos, ModSounds.TRIAL_SPAWNER_SPAWN_ITEM.get(), 1.0F, true);
                    spawn(level, pos, packet.data);
                }
                default -> {
                }
            }
        }

        /** The puff in front of a crafter, like the smoke of a dispenser but white. */
        private static void smoke(ClientLevel level, BlockPos pos, Direction side) {
            RandomSource random = level.random;
            int x = side.getStepX();
            int y = side.getStepY();
            int z = side.getStepZ();
            for (int i = 0; i < 10; i++) {
                double speed = random.nextDouble() * 0.2D + 0.01D;
                level.addParticle(ModParticles.WHITE_SMOKE.get(),
                        pos.getX() + 0.5D + x * 0.61D + (random.nextDouble() - 0.5D) * z * 0.5D,
                        pos.getY() + 0.5D + y * 0.61D + (random.nextDouble() - 0.5D) * y * 0.5D,
                        pos.getZ() + 0.5D + z * 0.61D + (random.nextDouble() - 0.5D) * x * 0.5D,
                        x * speed + random.nextGaussian() * 0.01D, y * speed + random.nextGaussian() * 0.01D, z * speed + random.nextGaussian() * 0.01D);
            }
        }

        private static ParticleOptions smallFlame(int data) {
            return data == 0 ? ParticleTypes.SMALL_FLAME : ParticleTypes.SOUL_FIRE_FLAME;
        }

        private static void sound(ClientLevel level, BlockPos pos, SoundEvent sound, float volume, boolean delay) {
            Later.playLocalSound(level, pos, sound, SoundSource.BLOCKS, volume, (level.random.nextFloat() - level.random.nextFloat()) * 0.2F + 1.0F, delay);
        }

        private static Vec3 around(BlockPos pos, RandomSource random) {
            return Vec3.atCenterOf(pos).add((random.nextDouble() - 0.5D) * 2.0D, (random.nextDouble() - 0.5D) * 2.0D, (random.nextDouble() - 0.5D) * 2.0D);
        }

        private static Vec3 drift(RandomSource random) {
            return new Vec3(random.nextGaussian() * 0.02D, random.nextGaussian() * 0.02D, random.nextGaussian() * 0.02D);
        }

        private static void spawn(ClientLevel level, BlockPos pos, int ominous) {
            for (int i = 0; i < 20; i++) {
                Vec3 at = around(pos, level.random);
                level.addParticle(ParticleTypes.SMOKE, at.x, at.y, at.z, 0.0D, 0.0D, 0.0D);
                level.addParticle(ominous == 1 ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.FLAME, at.x, at.y, at.z, 0.0D, 0.0D, 0.0D);
            }
        }

        private static void detect(ClientLevel level, BlockPos pos, int players, ParticleOptions particle) {
            RandomSource random = level.random;
            for (int i = 30 + Math.min(players, 10) * 5; i > 0; i--) {
                level.addParticle(particle, pos.getX() + 0.5D + (2.0F * random.nextFloat() - 1.0F) * 0.65D, pos.getY() + 0.1D + random.nextFloat() * 0.8D,
                        pos.getZ() + 0.5D + (2.0F * random.nextFloat() - 1.0F) * 0.65D, 0.0D, 0.0D, 0.0D);
            }
        }

        private static void eject(ClientLevel level, BlockPos pos) {
            RandomSource random = level.random;
            for (int i = 0; i < 20; i++) {
                double x = pos.getX() + 0.4D + random.nextDouble() * 0.2D;
                double y = pos.getY() + 0.4D + random.nextDouble() * 0.2D;
                double z = pos.getZ() + 0.4D + random.nextDouble() * 0.2D;
                Vec3 speed = drift(random);
                level.addParticle(ParticleTypes.SMALL_FLAME, x, y, z, speed.x, speed.y, speed.z * 0.25D);
                level.addParticle(ParticleTypes.SMOKE, x, y, z, speed.x, speed.y, speed.z);
            }
        }

        /** Pillars of dust: some under the target and more in a ring around it. */
        private static void smash(ClientLevel level, BlockPos pos, int amount) {
            RandomSource random = level.random;
            BlockParticleOption dust = new BlockParticleOption(ModParticles.DUST_PILLAR.get(), level.getBlockState(pos));
            Vec3 top = Vec3.atCenterOf(pos).add(0.0D, 0.5D, 0.0D);
            for (int i = 0; i < amount / 3.0F; i++) {
                level.addParticle(dust, top.x + random.nextGaussian() / 2.0D, top.y, top.z + random.nextGaussian() / 2.0D,
                        random.nextGaussian() * 0.2D, random.nextGaussian() * 0.2D, random.nextGaussian() * 0.2D);
            }
            for (int i = 0; i < amount / 1.5F; i++) {
                level.addParticle(dust, top.x + 3.5D * Math.cos(i) + random.nextGaussian() / 2.0D, top.y, top.z + 3.5D * Math.sin(i) + random.nextGaussian() / 2.0D,
                        random.nextGaussian() * 0.05D, random.nextGaussian() * 0.05D, random.nextGaussian() * 0.05D);
            }
        }
    }
}
