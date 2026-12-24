package fr.frostbreker.onetwentyone.garden;

import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.init.ModTags;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.SpawnUtil;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.MultifaceBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Optional;
import java.util.Queue;
import java.util.Set;
import java.util.UUID;

/** Keeps the creaking of a heart: calls it at night, lets it go at dawn, and bleeds resin when it is hurt. */
public class CreakingHeartBlockEntity extends BlockEntity {
    private static final int PLAYER_RANGE = 32;
    private static final double TOO_FAR = 34.0D;
    private static final int HURT_TICKS = 100;
    /** Time given to the world to load the creaking after the heart itself. */
    private static final long LOADING_TICKS = 30L;

    private static final SpawnUtil.Strategy ON_SOLID_GROUND = (level, below, ground, above, space) ->
            space.getCollisionShape(level, above).isEmpty() && !ground.is(BlockTags.LEAVES)
                    && Block.isFaceFull(ground.getCollisionShape(level, below), Direction.UP)
                    && level.noCollision(PaleGarden.CREAKING.get().getAABB(above.getX() + 0.5D, above.getY(), above.getZ() + 0.5D));

    @Nullable
    private Creaking creaking;
    @Nullable
    private UUID creakingId;
    private long age;
    private int nextUpdate;
    private int hurtTicks;
    @Nullable
    private Vec3 hurtPlace;
    private int signal;

    public CreakingHeartBlockEntity(BlockPos pos, BlockState state) {
        super(PaleGarden.CREAKING_HEART_ENTITY.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, CreakingHeartBlockEntity heart) {
        heart.tick((ServerLevel) level, pos, state);
    }

    private void tick(ServerLevel level, BlockPos pos, BlockState state) {
        this.age++;
        int newSignal = this.computeSignal();
        if (this.signal != newSignal) {
            this.signal = newSignal;
            level.updateNeighbourForOutputSignal(pos, state.getBlock());
        }
        if (this.hurtTicks > 0) {
            this.cry(level, pos);
        }
        if (this.nextUpdate-- >= 0) {
            return;
        }
        this.nextUpdate = level.random.nextInt(5) + 20;
        BlockState next = state.setValue(CreakingHeartBlock.STATE, !this.hasCreaking() && !CreakingHeartBlock.isRooted(state, level, pos) ? CreakingHeartState.UPROOTED
                : NightTime.isNight(level) ? CreakingHeartState.AWAKE : CreakingHeartState.DORMANT);
        if (next != state) {
            level.setBlock(pos, next, 3);
            if (next.getValue(CreakingHeartBlock.STATE) == CreakingHeartState.UPROOTED) {
                return;
            }
        }
        if (this.hasCreaking()) {
            Creaking mob = this.findCreaking();
            if (mob != null && (!NightTime.isNight(level) && !mob.isPersistenceRequired() || this.distance(mob) > TOO_FAR || mob.isPlayerInside())) {
                this.removeProtector(null);
            }
        } else if (next.getValue(CreakingHeartBlock.STATE) == CreakingHeartState.AWAKE && level.getDifficulty() != Difficulty.PEACEFUL
                && level.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING)
                && level.getNearestPlayer(pos.getX(), pos.getY(), pos.getZ(), PLAYER_RANGE, false) != null) {
            this.callCreaking(level, pos);
        }
    }

    private void callCreaking(ServerLevel level, BlockPos pos) {
        SpawnUtil.trySpawnMob(PaleGarden.CREAKING.get(), MobSpawnType.SPAWNER, level, pos, 5, 16, 8, ON_SOLID_GROUND).ifPresent(mob -> {
            level.gameEvent(mob, GameEvent.ENTITY_PLACE, mob.position());
            level.broadcastEntityEvent(mob, (byte) 60);
            mob.bindTo(pos);
            this.creaking = mob;
            this.creakingId = mob.getUUID();
            this.setChanged();
            mob.say(ModSounds.CREAKING_SPAWN.get());
            level.playSound(null, pos, ModSounds.CREAKING_HEART_SPAWN.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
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
        if (this.creaking != null && this.creaking.isRemoved()) {
            this.creaking = null;
            this.age = 0L;
        }
        if (this.creaking == null && this.level instanceof ServerLevel server) {
            if (server.getEntity(this.creakingId) instanceof Creaking mob) {
                this.creaking = mob;
            } else if (this.age >= LOADING_TICKS) {
                this.creakingId = null;
                this.setChanged();
            }
        }
        return this.creaking;
    }

    public boolean isProtector(Creaking mob) {
        return this.findCreaking() == mob;
    }

    private double distance(Creaking mob) {
        return Math.sqrt(mob.distanceToSqr(Vec3.atBottomCenterOf(this.worldPosition)));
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
            this.setChanged();
        }
    }

    // --- pain ---------------------------------------------------------------------------------------------------

    /** A player hit the creaking: it feels nothing, the tree bleeds. */
    public void creakingHurt() {
        Creaking mob = this.findCreaking();
        if (mob == null || !(this.level instanceof ServerLevel server) || this.hurtTicks > 0) {
            return;
        }
        this.sendTrail(server, mob, 20, false);
        if (this.getBlockState().getValue(CreakingHeartBlock.STATE) == CreakingHeartState.AWAKE) {
            int clumps = Mth.nextInt(server.random, 2, 3);
            for (int i = 0; i < clumps; i++) {
                this.spreadResin(server).ifPresent(pos -> {
                    server.playSound(null, pos, ModSounds.RESIN_PLACE.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
                    server.gameEvent(GameEvent.BLOCK_PLACE, pos, GameEvent.Context.of(this.getBlockState()));
                });
            }
        }
        this.hurtTicks = HURT_TICKS;
        this.hurtPlace = mob.getBoundingBox().getCenter();
    }

    private void cry(ServerLevel level, BlockPos pos) {
        Creaking mob = this.findCreaking();
        if (mob != null && this.hurtTicks > HURT_TICKS / 2) {
            this.sendTrail(level, mob, 1, true);
            this.sendTrail(level, mob, 1, false);
        }
        if (this.hurtTicks % 10 == 0 && this.hurtPlace != null) {
            if (mob != null) {
                this.hurtPlace = mob.getBoundingBox().getCenter();
            }
            float way = 0.2F + 0.8F * (HURT_TICKS - this.hurtTicks) / HURT_TICKS;
            Vec3 at = Vec3.atCenterOf(pos).subtract(this.hurtPlace).scale(way).add(this.hurtPlace);
            level.playSound(null, BlockPos.containing(at), ModSounds.CREAKING_HEART_HURT.get(), SoundSource.BLOCKS, this.hurtTicks / 2.0F / HURT_TICKS + 0.5F, 1.0F);
        }
        this.hurtTicks--;
    }

    private void sendTrail(ServerLevel level, Creaking mob, int count, boolean fromHeart) {
        RandomSource random = level.random;
        for (int i = 0; i < count; i++) {
            AABB box = mob.getBoundingBox();
            Vec3 body = new Vec3(box.minX + random.nextDouble() * box.getXsize(), box.minY + random.nextDouble() * box.getYsize(), box.minZ + random.nextDouble() * box.getZsize());
            Vec3 heart = Vec3.atLowerCornerOf(this.worldPosition).add(random.nextDouble(), random.nextDouble(), random.nextDouble());
            Vec3 from = fromHeart ? heart : body;
            TrailParticleOption trail = new TrailParticleOption(fromHeart ? body : heart, fromHeart ? Creaking.ORANGE : Creaking.GRAY, random.nextInt(40) + 10);
            for (ServerPlayer player : level.players()) {
                level.sendParticles(player, trail, true, from.x, from.y, from.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
            }
        }
    }

    /** Puts one face of resin on the logs that touch the heart, at most two logs away. */
    private Optional<BlockPos> spreadResin(ServerLevel level) {
        Queue<BlockPos> next = new ArrayDeque<>();
        Set<BlockPos> seen = new HashSet<>();
        next.add(this.worldPosition);
        seen.add(this.worldPosition);
        for (int visited = 0; visited < 64 && !next.isEmpty(); visited++) {
            BlockPos log = next.poll();
            if (level.getBlockState(log).is(ModTags.PALE_OAK_LOGS)) {
                for (Direction direction : Util.shuffledCopy(Direction.values(), level.random)) {
                    BlockPos pos = log.relative(direction);
                    BlockState state = level.getBlockState(pos);
                    if (state.isAir()) {
                        state = PaleGarden.RESIN_CLUMP.get().defaultBlockState();
                    } else if (state.is(Blocks.WATER) && state.getFluidState().isSource()) {
                        state = PaleGarden.RESIN_CLUMP.get().defaultBlockState().setValue(BlockStateProperties.WATERLOGGED, true);
                    }
                    if (state.is(PaleGarden.RESIN_CLUMP.get()) && !MultifaceBlock.hasFace(state, direction.getOpposite())) {
                        level.setBlock(pos, state.setValue(MultifaceBlock.getFaceProperty(direction.getOpposite()), true), 3);
                        return Optional.of(pos);
                    }
                }
            }
            for (Direction direction : Util.shuffledCopy(Direction.values(), level.random)) {
                BlockPos pos = log.relative(direction);
                if (pos.distManhattan(this.worldPosition) <= 2 && level.getBlockState(pos).is(ModTags.PALE_OAK_LOGS) && seen.add(pos)) {
                    next.add(pos);
                }
            }
        }
        return Optional.empty();
    }

    // --- redstone -----------------------------------------------------------------------------------------------

    public int getSignal() {
        return this.signal;
    }

    private int computeSignal() {
        Creaking mob = this.findCreaking();
        return mob == null ? 0 : 15 - Mth.floor(Mth.clamp(this.distance(mob), 0.0D, 32.0D) / 32.0D * 15.0D);
    }

    // --- data ---------------------------------------------------------------------------------------------------

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        this.creaking = null;
        this.creakingId = tag.hasUUID("creaking") ? tag.getUUID("creaking") : null;
        this.age = 0L;
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        if (this.creakingId != null) {
            tag.putUUID("creaking", this.creakingId);
        }
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag() {
        return this.saveWithoutMetadata();
    }
}
