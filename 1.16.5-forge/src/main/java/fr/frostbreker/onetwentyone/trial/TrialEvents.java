package fr.frostbreker.onetwentyone.trial;

import com.github.bsideup.jabel.Desugar;
import fr.frostbreker.onetwentyone.block.VaultBlock;
import fr.frostbreker.onetwentyone.block.entity.VaultBlockEntity;
import fr.frostbreker.onetwentyone.compat.Cliffs;
import fr.frostbreker.onetwentyone.init.ModParticles;
import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.network.ModNetwork;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.client.Minecraft;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.network.PacketBuffer;
import net.minecraft.particles.BlockParticleData;
import net.minecraft.particles.IParticleData;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.util.Direction;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.network.NetworkEvent;

import java.util.Random;
import java.util.function.Supplier;

/** The particles and sounds that 1.21 sends as level events, with the same numbers. */
@Desugar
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

    public static void send(ServerWorld level, int event, BlockPos pos, int data) {
        for (ServerPlayerEntity player : level.players()) {
            if (player.distanceToSqr(Vector3d.atCenterOf(pos)) < 4096.0D) {
                ModNetwork.sendTo(player, new TrialEvents(event, pos, data));
            }
        }
    }

    public static void encode(TrialEvents packet, PacketBuffer buf) {
        buf.writeVarInt(packet.event);
        buf.writeBlockPos(packet.pos);
        buf.writeVarInt(packet.data);
    }

    public static TrialEvents decode(PacketBuffer buf) {
        return new TrialEvents(buf.readVarInt(), buf.readBlockPos(), buf.readVarInt());
    }

    public static void handle(TrialEvents packet, Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> Client.show(packet)));
        context.get().setPacketHandled(true);
    }

    private static final class Client {
        private static void show(TrialEvents packet) {
            ClientWorld level = Minecraft.getInstance().level;
            if (level == null) {
                return;
            }
            BlockPos pos = packet.pos;
            Random random = level.random;
            switch (packet.event) {
                case CRAFTER_CRAFT -> Later.playLocalSound(level, pos, ModSounds.CRAFTER_CRAFT.get(), SoundCategory.BLOCKS, 1.0F, 1.0F, false);
                case CRAFTER_FAIL -> Later.playLocalSound(level, pos, ModSounds.CRAFTER_FAIL.get(), SoundCategory.BLOCKS, 1.0F, 1.0F, false);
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
                        Vector3d at = around(pos, random);
                        Vector3d speed = drift(random);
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
                            Vector3d at = VaultBlockEntity.insideCage(pos, random);
                            level.addParticle(ParticleTypes.SMOKE, at.x, at.y, at.z, 0.0D, 0.0D, 0.0D);
                            level.addParticle(smallFlame(packet.data), at.x, at.y, at.z, 0.0D, 0.0D, 0.0D);
                        }
                        sound(level, pos, ModSounds.VAULT_ACTIVATE.get(), 1.0F, true);
                    }
                }
                case VAULT_DEACTIVATE -> {
                    for (int i = 0; i < 20; i++) {
                        Vector3d speed = drift(random);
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
        private static void smoke(ClientWorld level, BlockPos pos, Direction side) {
            Random random = level.random;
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

        private static IParticleData smallFlame(int data) {
            return data == 0 ? Cliffs.particle("small_flame", ParticleTypes.FLAME) : ParticleTypes.SOUL_FIRE_FLAME;
        }

        private static void sound(ClientWorld level, BlockPos pos, SoundEvent sound, float volume, boolean delay) {
            Later.playLocalSound(level, pos, sound, SoundCategory.BLOCKS, volume, (level.random.nextFloat() - level.random.nextFloat()) * 0.2F + 1.0F, delay);
        }

        private static Vector3d around(BlockPos pos, Random random) {
            return Vector3d.atCenterOf(pos).add((random.nextDouble() - 0.5D) * 2.0D, (random.nextDouble() - 0.5D) * 2.0D, (random.nextDouble() - 0.5D) * 2.0D);
        }

        private static Vector3d drift(Random random) {
            return new Vector3d(random.nextGaussian() * 0.02D, random.nextGaussian() * 0.02D, random.nextGaussian() * 0.02D);
        }

        private static void spawn(ClientWorld level, BlockPos pos, int ominous) {
            for (int i = 0; i < 20; i++) {
                Vector3d at = around(pos, level.random);
                level.addParticle(ParticleTypes.SMOKE, at.x, at.y, at.z, 0.0D, 0.0D, 0.0D);
                level.addParticle(ominous == 1 ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.FLAME, at.x, at.y, at.z, 0.0D, 0.0D, 0.0D);
            }
        }

        private static void detect(ClientWorld level, BlockPos pos, int players, IParticleData particle) {
            Random random = level.random;
            for (int i = 30 + Math.min(players, 10) * 5; i > 0; i--) {
                level.addParticle(particle, pos.getX() + 0.5D + (2.0F * random.nextFloat() - 1.0F) * 0.65D, pos.getY() + 0.1D + random.nextFloat() * 0.8D,
                        pos.getZ() + 0.5D + (2.0F * random.nextFloat() - 1.0F) * 0.65D, 0.0D, 0.0D, 0.0D);
            }
        }

        private static void eject(ClientWorld level, BlockPos pos) {
            Random random = level.random;
            for (int i = 0; i < 20; i++) {
                double x = pos.getX() + 0.4D + random.nextDouble() * 0.2D;
                double y = pos.getY() + 0.4D + random.nextDouble() * 0.2D;
                double z = pos.getZ() + 0.4D + random.nextDouble() * 0.2D;
                Vector3d speed = drift(random);
                level.addParticle(Cliffs.particle("small_flame", ParticleTypes.FLAME), x, y, z, speed.x, speed.y, speed.z * 0.25D);
                level.addParticle(ParticleTypes.SMOKE, x, y, z, speed.x, speed.y, speed.z);
            }
        }

        /** Pillars of dust: some under the target and more in a ring around it. */
        private static void smash(ClientWorld level, BlockPos pos, int amount) {
            Random random = level.random;
            BlockParticleData dust = new BlockParticleData(ModParticles.DUST_PILLAR.get(), level.getBlockState(pos));
            Vector3d top = Vector3d.atCenterOf(pos).add(0.0D, 0.5D, 0.0D);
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
