package fr.frostbreker.onetwentyone.garden;

import fr.frostbreker.onetwentyone.common.compat.C;
import fr.frostbreker.onetwentyone.common.compat.ParticleType;
import fr.frostbreker.onetwentyone.compat.GameEvent;
import fr.frostbreker.onetwentyone.compat.SpawnReason;
import fr.frostbreker.onetwentyone.compat.SpawnUtil;
import fr.frostbreker.onetwentyone.compat.SyncedTileEntity;
import fr.frostbreker.onetwentyone.init.ModParticles;
import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.init.ModTags;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ITickable;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import javax.annotation.Nullable;
import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Optional;
import java.util.Queue;
import java.util.Random;
import java.util.Set;
import java.util.UUID;

/** Keeps the creaking of a heart: calls it at night, lets it go at dawn, and bleeds resin when it is hurt. */
public class CreakingHeartBlockEntity extends SyncedTileEntity implements ITickable {
    private static final int PLAYER_RANGE = 32;
    private static final double TOO_FAR = 34.0D;
    private static final int HURT_TICKS = 100;
    /** Time given to the world to load the creaking after the heart itself. */
    private static final long LOADING_TICKS = 30L;

    private static final SpawnUtil.Strategy ON_SOLID_GROUND = (level, below, ground, above, space) ->
            C.isPassable(level, above) && ground.getMaterial() != Material.LEAVES
                    && C.isFaceSturdy(ground, level, below, EnumFacing.UP)
                    && level.getCollisionBoxes(null, Later.box(C.atBottomCenterOf(above).add(0.0D, 1.35D, 0.0D), 0.9D).expand(0.0D, 0.9D, 0.0D).expand(0.0D, -0.9D, 0.0D)).isEmpty();

    @Nullable
    private Creaking creaking;
    @Nullable
    private UUID creakingId;
    private long age;
    private int nextUpdate;
    private int hurtTicks;
    @Nullable
    private Vec3d hurtPlace;
    private int signal;
    /** Grown by the world: it gives experience. */
    private boolean natural;

    public CreakingHeartBlockEntity() {
        super();
    }

    @Override
    public void update() {
        if (!C.isStillOn(this, CreakingHeartBlock.class)) {
            return;
        }
        if (!this.world.isRemote && C.stateOf(this).getValue(CreakingHeartBlock.STATE) != CreakingHeartState.UPROOTED) {
            serverTick(this.world, this.pos, C.stateOf(this), this);
        }
    }

    public static void serverTick(World level, BlockPos pos, IBlockState state, CreakingHeartBlockEntity heart) {
        heart.tick((WorldServer) level, pos, state);
    }

    private void tick(WorldServer level, BlockPos pos, IBlockState state) {
        this.age++;
        int newSignal = this.computeSignal();
        if (this.signal != newSignal) {
            this.signal = newSignal;
            level.updateComparatorOutputLevel(pos, state.getBlock());
        }
        if (this.hurtTicks > 0) {
            this.cry(level, pos);
        }
        if (this.nextUpdate-- >= 0) {
            return;
        }
        this.nextUpdate = level.rand.nextInt(5) + 20;
        IBlockState next = state.withProperty(CreakingHeartBlock.STATE, !this.hasCreaking() && !CreakingHeartBlock.isRooted(state, level, pos) ? CreakingHeartState.UPROOTED
                : NightTime.isNight(level) ? CreakingHeartState.AWAKE : CreakingHeartState.DORMANT);
        if (next != state) {
            level.setBlockState(pos, next, 3);
            if (next.getValue(CreakingHeartBlock.STATE) == CreakingHeartState.UPROOTED) {
                return;
            }
        }
        if (this.hasCreaking()) {
            Creaking mob = this.findCreaking();
            if (mob != null && (!NightTime.isNight(level) && !mob.isNoDespawnRequired() || this.distance(mob) > TOO_FAR || mob.isPlayerInside())) {
                this.removeProtector(null);
            }
        } else if (next.getValue(CreakingHeartBlock.STATE) == CreakingHeartState.AWAKE && level.getDifficulty() != EnumDifficulty.PEACEFUL
                && level.getGameRules().getBoolean("doMobSpawning")
                && level.getClosestPlayer(pos.getX(), pos.getY(), pos.getZ(), PLAYER_RANGE, false) != null) {
            this.callCreaking(level, pos);
        }
    }

    private void callCreaking(WorldServer level, BlockPos pos) {
        SpawnUtil.trySpawnMob(PaleGarden.CREAKING.get(), SpawnReason.SPAWNER, level, pos, 5, 16, 8, ON_SOLID_GROUND).ifPresent(mob -> {
            GameEvent.post(level, mob, GameEvent.ENTITY_PLACE, mob.getPosition());
            level.setEntityState(mob, (byte) 60);
            mob.bindTo(pos);
            this.creaking = mob;
            this.creakingId = mob.getUniqueID();
            this.markDirty();
            mob.say(ModSounds.CREAKING_SPAWN.get());
            level.playSound(null, pos, ModSounds.CREAKING_HEART_SPAWN.get(), SoundCategory.BLOCKS, 1.0F, 1.0F);
        });
    }

    // --- the creaking -------------------------------------------------------------------------------------------

    private boolean hasCreaking() {
        return this.creakingId != null;
    }

    @Nullable
    private Creaking findCreaking() {
        if (this.creakingId == null) {
            return null;
        }
        if (this.creaking != null && this.creaking.isDead) {
            this.creaking = null;
            this.age = 0L;
        }
        if (this.creaking == null && this.world instanceof WorldServer server) {
            if (server.getEntityFromUuid(this.creakingId) instanceof Creaking mob) {
                this.creaking = mob;
            } else if (this.age >= LOADING_TICKS) {
                this.creakingId = null;
                this.markDirty();
            }
        }
        return this.creaking;
    }

    public boolean isProtector(Creaking mob) {
        return this.findCreaking() == mob;
    }

    private double distance(Creaking mob) {
        return Math.sqrt(C.distanceToSqr(mob, C.atBottomCenterOf(this.pos)));
    }

    /** Sends the creaking away: at once, or with its slow death when somebody broke the heart. */
    public void removeProtector(@Nullable DamageSource source) {
        Creaking mob = this.findCreaking();
        if (mob != null) {
            if (source == null) {
                mob.crumble();
            } else {
                mob.startDeath(source);
            }
            this.creaking = null;
            this.creakingId = null;
            this.markDirty();
        }
    }

    // --- pain ---------------------------------------------------------------------------------------------------

    /** A player hit the creaking: it feels nothing, the tree bleeds. */
    public void creakingHurt() {
        Creaking mob = this.findCreaking();
        if (mob == null || !(this.world instanceof WorldServer server) || this.hurtTicks > 0) {
            return;
        }
        this.sendTrail(server, mob, 20, false);
        if (C.stateOf(this).getValue(CreakingHeartBlock.STATE) == CreakingHeartState.AWAKE) {
            int clumps = MathHelper.getInt(server.rand, 2, 3);
            for (int i = 0; i < clumps; i++) {
                this.spreadResin(server).ifPresent(pos -> {
                    server.playSound(null, pos, ModSounds.RESIN_PLACE.get(), SoundCategory.BLOCKS, 1.0F, 1.0F);
                    GameEvent.post(server, GameEvent.BLOCK_PLACE, pos);
                });
            }
        }
        this.hurtTicks = HURT_TICKS;
        this.hurtPlace = mob.getEntityBoundingBox().getCenter();
    }

    private void cry(WorldServer level, BlockPos pos) {
        Creaking mob = this.findCreaking();
        if (mob != null && this.hurtTicks > HURT_TICKS / 2) {
            this.sendTrail(level, mob, 1, true);
            this.sendTrail(level, mob, 1, false);
        }
        if (this.hurtTicks % 10 == 0 && this.hurtPlace != null) {
            if (mob != null) {
                this.hurtPlace = mob.getEntityBoundingBox().getCenter();
            }
            float way = 0.2F + 0.8F * (HURT_TICKS - this.hurtTicks) / HURT_TICKS;
            Vec3d at = C.atCenterOf(pos).subtract(this.hurtPlace).scale(way).add(this.hurtPlace);
            level.playSound(null, new BlockPos(at), ModSounds.CREAKING_HEART_HURT.get(), SoundCategory.BLOCKS, this.hurtTicks / 2.0F / HURT_TICKS + 0.5F, 1.0F);
        }
        this.hurtTicks--;
    }

    private void sendTrail(WorldServer level, Creaking mob, int count, boolean fromHeart) {
        Random random = level.rand;
        for (int i = 0; i < count; i++) {
            AxisAlignedBB box = mob.getEntityBoundingBox();
            Vec3d body = new Vec3d(box.minX + random.nextDouble() * (box.maxX - box.minX), box.minY + random.nextDouble() * (box.maxY - box.minY), box.minZ + random.nextDouble() * (box.maxZ - box.minZ));
            Vec3d heart = new Vec3d(this.pos).add(random.nextDouble(), random.nextDouble(), random.nextDouble());
            Vec3d from = fromHeart ? heart : body;
            ParticleType trail = ModParticles.trail(fromHeart ? body : heart, fromHeart ? Creaking.ORANGE : Creaking.GRAY, random.nextInt(40) + 10);
            C.sendParticles(level, trail, from.x, from.y, from.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
    }

    /** Puts one face of resin on the logs that touch the heart, at most two logs away. */
    private Optional<BlockPos> spreadResin(WorldServer level) {
        Queue<BlockPos> next = new ArrayDeque<>();
        Set<BlockPos> seen = new HashSet<>();
        next.add(this.pos);
        seen.add(this.pos);
        for (int visited = 0; visited < 64 && !next.isEmpty(); visited++) {
            BlockPos log = next.poll();
            if (C.is(level.getBlockState(log), ModTags.PALE_OAK_LOGS)) {
                for (EnumFacing direction : Later.shuffled(EnumFacing.values(), level.rand)) {
                    BlockPos pos = log.offset(direction);
                    IBlockState state = level.getBlockState(pos);
                    if (state.getMaterial() == Material.AIR) {
                        state = PaleGarden.RESIN_CLUMP.get().getDefaultState();
                    }
                    if (state.getBlock() instanceof ResinClumpBlock && !ResinClumpBlock.hasFace(state, direction.getOpposite())) {
                        level.setBlockState(pos, ResinClumpBlock.withFace(state, direction.getOpposite(), true), 3);
                        return Optional.of(pos);
                    }
                }
            }
            for (EnumFacing direction : Later.shuffled(EnumFacing.values(), level.rand)) {
                BlockPos pos = log.offset(direction);
                if (Math.abs(pos.getX() - this.pos.getX()) + Math.abs(pos.getY() - this.pos.getY()) + Math.abs(pos.getZ() - this.pos.getZ()) <= 2 && C.is(level.getBlockState(pos), ModTags.PALE_OAK_LOGS) && seen.add(pos)) {
                    next.add(pos);
                }
            }
        }
        return Optional.empty();
    }

    public boolean isNatural() {
        return this.natural;
    }

    public void setNatural() {
        this.natural = true;
        this.markDirty();
    }

    // --- redstone -----------------------------------------------------------------------------------------------

    public int getSignal() {
        return this.signal;
    }

    private int computeSignal() {
        Creaking mob = this.findCreaking();
        return mob == null ? 0 : 15 - MathHelper.floor(MathHelper.clamp(this.distance(mob), 0.0D, 32.0D) / 32.0D * 15.0D);
    }

    // --- data ---------------------------------------------------------------------------------------------------

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        this.natural = tag.getBoolean("natural");
        this.creaking = null;
        this.creakingId = tag.hasUniqueId("creaking") ? tag.getUniqueId("creaking") : null;
        this.age = 0L;
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        tag.setBoolean("natural", this.natural);
        if (this.creakingId != null) {
            tag.setUniqueId("creaking", this.creakingId);
        }
        return tag;
    }
}
