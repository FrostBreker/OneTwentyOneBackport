package fr.frostbreker.onetwentyone.block.entity;

import fr.frostbreker.onetwentyone.block.TrialSpawnerBlock;
import fr.frostbreker.onetwentyone.entity.OminousItemSpawner;
import fr.frostbreker.onetwentyone.init.ModBlockEntities;
import fr.frostbreker.onetwentyone.init.ModEffects;
import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.rule.WorldRules;
import fr.frostbreker.onetwentyone.trial.ChamberLoot;
import fr.frostbreker.onetwentyone.trial.TrialEvents;
import fr.frostbreker.onetwentyone.trial.TrialSpawnerConfig;
import fr.frostbreker.onetwentyone.trial.TrialSpawnerState;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.SpawnData;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.ForgeEventFactory;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;

public class TrialSpawnerBlockEntity extends BlockEntity {
    private static final int MOB_TRACKING_DISTANCE = 47;
    private static final int DELAY_BEFORE_REWARD = 40;
    private static final int DELAY_BETWEEN_REWARDS = 30;
    private static final int TICKS_BETWEEN_OMINOUS_ITEMS = 160;

    private CompoundTag normalTag = new CompoundTag();
    private CompoundTag ominousTag = new CompoundTag();
    private TrialSpawnerConfig normalConfig = new TrialSpawnerConfig(this.normalTag);
    private TrialSpawnerConfig ominousConfig = this.normalConfig;
    private int cooldownLength = 36000;
    private int playerRange = 14;

    private final Set<UUID> players = new LinkedHashSet<>();
    private final Set<UUID> mobs = new LinkedHashSet<>();
    private long cooldownEndsAt;
    private long nextMobAt;
    private int spawned;
    @Nullable
    private CompoundTag nextMob;
    @Nullable
    private ResourceLocation rewardTable;

    @Nullable
    private List<ItemStack> ominousItems;
    @Nullable
    private Entity shownMob;
    private double spin;
    private double lastSpin;

    public TrialSpawnerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.TRIAL_SPAWNER.get(), pos, state);
    }

    // --- state --------------------------------------------------------------------------------------------------

    public TrialSpawnerState getState() {
        return this.getBlockState().getValue(TrialSpawnerBlock.STATE);
    }

    public boolean isOminous() {
        return this.getBlockState().getValue(TrialSpawnerBlock.OMINOUS);
    }

    public TrialSpawnerConfig getConfig() {
        return this.isOminous() ? this.ominousConfig : this.normalConfig;
    }

    /** The mob of both fights. */
    public void setMob(EntityType<?> type) {
        CompoundTag entity = new CompoundTag();
        entity.putString("id", Registry.ENTITY_TYPE.getKey(type).toString());
        CompoundTag data = this.nextMob == null ? new CompoundTag() : this.nextMob.copy();
        data.put("entity", entity);
        this.nextMob = data;
        TrialSpawnerConfig.changed(this);
    }

    /** What comes out next, chosen now if nothing is chosen yet. Empty when the spawner has no mob. */
    private CompoundTag nextMob(RandomSource random) {
        if (this.nextMob == null) {
            CompoundTag picked = this.getConfig().pickMob(random);
            this.nextMob = picked == null ? new CompoundTag() : picked.copy();
            TrialSpawnerConfig.changed(this);
        }
        return this.nextMob;
    }

    private boolean hasMob(RandomSource random) {
        return this.nextMob(random).getCompound("entity").contains("id", Tag.TAG_STRING) || this.getConfig().hasMobs();
    }

    private void reset() {
        this.players.clear();
        this.spawned = 0;
        this.nextMobAt = 0L;
        this.cooldownEndsAt = 0L;
        this.mobs.clear();
        this.nextMob = null;
    }

    // --- server -------------------------------------------------------------------------------------------------

    public static void serverTick(Level level, BlockPos pos, BlockState state, TrialSpawnerBlockEntity spawner) {
        if (WorldRules.allows(level, WorldRules.SPAWNERS)) {
            spawner.tick((ServerLevel) level, pos);
        }
    }

    private void tick(ServerLevel level, BlockPos pos) {
        if (this.mobs.removeIf(id -> this.isLost(level, id))) {
            this.nextMobAt = level.getGameTime() + this.getConfig().ticksBetweenSpawn;
        }
        TrialSpawnerState state = this.getState();
        TrialSpawnerState next = this.nextState(level, pos, state);
        if (next != state) {
            this.setChanged();
            level.setBlockAndUpdate(pos, this.getBlockState().setValue(TrialSpawnerBlock.STATE, next));
        }
    }

    private boolean isLost(ServerLevel level, UUID id) {
        Entity mob = level.getEntity(id);
        return mob == null || !mob.isAlive() || mob.level != level || mob.blockPosition().distSqr(this.worldPosition) > MOB_TRACKING_DISTANCE * MOB_TRACKING_DISTANCE;
    }

    private TrialSpawnerState nextState(ServerLevel level, BlockPos pos, TrialSpawnerState state) {
        long time = level.getGameTime();
        switch (state) {
            case INACTIVE:
                return this.nextMob(level.random).getCompound("entity").contains("id", Tag.TAG_STRING) ? TrialSpawnerState.WAITING_FOR_PLAYERS : state;
            case WAITING_FOR_PLAYERS:
                if (!canFight(level)) {
                    this.reset();
                    return state;
                }
                if (!this.hasMob(level.random)) {
                    return TrialSpawnerState.INACTIVE;
                }
                this.detectPlayers(level, pos);
                return this.players.isEmpty() ? state : TrialSpawnerState.ACTIVE;
            case ACTIVE:
                if (!canFight(level)) {
                    this.reset();
                    return TrialSpawnerState.WAITING_FOR_PLAYERS;
                }
                return this.hasMob(level.random) ? this.fight(level, pos) : TrialSpawnerState.INACTIVE;
            case WAITING_FOR_REWARD_EJECTION:
                if (time < this.cooldownEndsAt - this.cooldownLength + DELAY_BEFORE_REWARD) {
                    return state;
                }
                level.playSound(null, pos, ModSounds.TRIAL_SPAWNER_OPEN_SHUTTER.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
                return TrialSpawnerState.EJECTING_REWARD;
            case EJECTING_REWARD:
                if ((time - (this.cooldownEndsAt - this.cooldownLength)) % DELAY_BETWEEN_REWARDS != 0L) {
                    return state;
                }
                if (this.players.isEmpty()) {
                    level.playSound(null, pos, ModSounds.TRIAL_SPAWNER_CLOSE_SHUTTER.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
                    this.rewardTable = null;
                    return TrialSpawnerState.COOLDOWN;
                }
                this.ejectReward(level, pos);
                return state;
            default:
                this.detectPlayers(level, pos);
                if (!this.players.isEmpty()) {
                    this.spawned = 0;
                    this.nextMobAt = 0L;
                    return TrialSpawnerState.ACTIVE;
                }
                if (time < this.cooldownEndsAt) {
                    return state;
                }
                level.setBlock(pos, this.getBlockState().setValue(TrialSpawnerBlock.OMINOUS, false), 3);
                this.reset();
                return TrialSpawnerState.WAITING_FOR_PLAYERS;
        }
    }

    private static boolean canFight(ServerLevel level) {
        return level.getDifficulty() != Difficulty.PEACEFUL && level.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING);
    }

    private TrialSpawnerState fight(ServerLevel level, BlockPos pos) {
        TrialSpawnerConfig config = this.getConfig();
        int more = Math.max(0, this.players.size() - 1);
        this.detectPlayers(level, pos);
        if (this.isOminous()) {
            this.dropOminousItem(level, pos);
        }
        long time = level.getGameTime();
        if (this.spawned >= config.totalMobs(more)) {
            if (this.mobs.isEmpty()) {
                this.cooldownEndsAt = time + this.cooldownLength;
                this.spawned = 0;
                this.nextMobAt = 0L;
                return TrialSpawnerState.WAITING_FOR_REWARD_EJECTION;
            }
        } else if (time >= this.nextMobAt && this.mobs.size() < config.simultaneousMobs(more)) {
            Entity mob = this.spawnMob(level, pos);
            if (mob != null) {
                this.mobs.add(mob.getUUID());
                this.spawned++;
                this.nextMobAt = time + config.ticksBetweenSpawn;
                CompoundTag next = config.pickMob(level.random);
                if (next != null) {
                    this.nextMob = next.copy();
                }
                TrialSpawnerConfig.changed(this);
            }
        }
        return TrialSpawnerState.ACTIVE;
    }

    // --- players ------------------------------------------------------------------------------------------------

    private List<ServerPlayer> playersInRange(ServerLevel level, BlockPos pos, boolean inSight) {
        return level.getPlayers(player -> player.blockPosition().closerThan(pos, this.playerRange) && !player.isCreative() && !player.isSpectator()
                && (!inSight || inSight(level, Vec3.atCenterOf(pos), player.getEyePosition())));
    }

    private static boolean inSight(Level level, Vec3 center, Vec3 from) {
        BlockHitResult hit = level.clip(new ClipContext(from, center, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, null));
        return hit.getType() == HitResult.Type.MISS || hit.getBlockPos().equals(new BlockPos(center));
    }

    /** Looks for new players once per second. A player with an omen makes the spawner ominous, even while it rests. */
    private void detectPlayers(ServerLevel level, BlockPos pos) {
        if ((pos.asLong() + level.getGameTime()) % 20L != 0L || this.getState() == TrialSpawnerState.COOLDOWN && this.isOminous()) {
            return;
        }
        List<ServerPlayer> seen = this.playersInRange(level, pos, true);
        boolean turned = false;
        if (!this.isOminous()) {
            Player bearer = this.omenBearer(seen);
            if (bearer != null) {
                MobEffectInstance omen = bearer.getEffect(MobEffects.BAD_OMEN);
                if (omen != null && !bearer.hasEffect(ModEffects.TRIAL_OMEN.get())) {
                    bearer.removeEffect(MobEffects.BAD_OMEN);
                    bearer.addEffect(new MobEffectInstance(ModEffects.TRIAL_OMEN.get(), 18000 * (omen.getAmplifier() + 1), 0));
                }
                TrialEvents.send(level, TrialEvents.BECOME_OMINOUS, new BlockPos(bearer.getEyePosition()), 0);
                this.becomeOminous(level, pos);
                turned = true;
            }
        }
        if (this.getState() == TrialSpawnerState.COOLDOWN && !turned) {
            return;
        }
        boolean added = false;
        for (ServerPlayer player : this.players.isEmpty() ? seen : this.playersInRange(level, pos, false)) {
            added |= this.players.add(player.getUUID());
        }
        if (added) {
            this.nextMobAt = Math.max(level.getGameTime() + 40L, this.nextMobAt);
            if (!turned) {
                TrialEvents.send(level, this.isOminous() ? TrialEvents.DETECT_PLAYER_OMINOUS : TrialEvents.DETECT_PLAYER, pos, this.players.size());
            }
        }
    }

    @Nullable
    private Player omenBearer(List<ServerPlayer> seen) {
        Player bad = null;
        for (Player player : seen) {
            if (player.hasEffect(ModEffects.TRIAL_OMEN.get())) {
                return player;
            }
            if (player.hasEffect(MobEffects.BAD_OMEN)) {
                bad = player;
            }
        }
        return bad;
    }

    private void becomeOminous(ServerLevel level, BlockPos pos) {
        level.setBlock(pos, this.getBlockState().setValue(TrialSpawnerBlock.OMINOUS, true), 3);
        TrialEvents.send(level, TrialEvents.BECOME_OMINOUS, pos, 1);
        for (UUID id : this.mobs) {
            Entity mob = level.getEntity(id);
            if (mob != null) {
                TrialEvents.send(level, TrialEvents.SPAWN_MOB_AT, mob.blockPosition(), 0);
                mob.discard();
            }
        }
        if (this.ominousConfig.hasMobs()) {
            this.nextMob = null;
        }
        this.spawned = 0;
        this.mobs.clear();
        this.nextMobAt = level.getGameTime() + this.ominousConfig.ticksBetweenSpawn;
        this.cooldownEndsAt = level.getGameTime() + TICKS_BETWEEN_OMINOUS_ITEMS;
        TrialSpawnerConfig.changed(this);
    }

    // --- mobs ---------------------------------------------------------------------------------------------------

    @Nullable
    private Entity spawnMob(ServerLevel level, BlockPos pos) {
        RandomSource random = level.random;
        CompoundTag data = this.nextMob(random);
        CompoundTag entityTag = data.getCompound("entity");
        Optional<EntityType<?>> type = EntityType.by(entityTag);
        if (type.isEmpty()) {
            return null;
        }
        int range = this.getConfig().spawnRange;
        ListTag place = entityTag.getList("Pos", Tag.TAG_DOUBLE);
        double x = place.size() >= 1 ? place.getDouble(0) : pos.getX() + (random.nextDouble() - random.nextDouble()) * range + 0.5D;
        double y = place.size() >= 2 ? place.getDouble(1) : pos.getY() + random.nextInt(3) - 1;
        double z = place.size() >= 3 ? place.getDouble(2) : pos.getZ() + (random.nextDouble() - random.nextDouble()) * range + 0.5D;
        BlockPos at = new BlockPos(x, y, z);
        if (!level.noCollision(type.get().getAABB(x, y, z)) || !inSight(level, Vec3.atCenterOf(pos), new Vec3(x, y, z)) || !fits(level, type.get(), at, data)) {
            return null;
        }
        Entity entity = EntityType.loadEntityRecursive(entityTag, level, loaded -> {
            loaded.moveTo(x, y, z, random.nextFloat() * 360.0F, 0.0F);
            return loaded;
        });
        if (entity == null) {
            return null;
        }
        if (entity instanceof Mob mob) {
            if (!mob.checkSpawnObstruction(level)) {
                return null;
            }
            if (entityTag.size() == 1 && !ForgeEventFactory.doSpecialSpawn(mob, level, (float) x, (float) y, (float) z, null, MobSpawnType.SPAWNER)) {
                mob.finalizeSpawn(level, level.getCurrentDifficultyAt(at), MobSpawnType.SPAWNER, null, null);
            }
            mob.setPersistenceRequired();
            if (data.contains("equipment", Tag.TAG_COMPOUND)) {
                CompoundTag equipment = data.getCompound("equipment");
                ChamberLoot.equip(level, mob, new ResourceLocation(equipment.getString("loot_table")), equipment.getFloat("slot_drop_chances"));
            }
        }
        if (!level.tryAddFreshEntityWithPassengers(entity)) {
            return null;
        }
        int flame = this.isOminous() ? 1 : 0;
        TrialEvents.send(level, TrialEvents.SPAWN_MOB, pos, flame);
        TrialEvents.send(level, TrialEvents.SPAWN_MOB_AT, at, flame);
        level.gameEvent(entity, GameEvent.ENTITY_PLACE, at);
        return entity;
    }

    /** Monsters come at any light. */
    private static boolean fits(ServerLevel level, EntityType<?> type, BlockPos at, CompoundTag data) {
        if (type.getCategory() != MobCategory.MONSTER && !SpawnPlacements.checkSpawnRules(type, level, MobSpawnType.SPAWNER, at, level.random)) {
            return false;
        }
        if (!data.contains("custom_spawn_rules", Tag.TAG_COMPOUND)) {
            return true;
        }
        Optional<SpawnData> rules = SpawnData.CODEC.parse(NbtOps.INSTANCE, data).result();
        return rules.isEmpty() || rules.get().getCustomSpawnRules().isEmpty()
                || rules.get().getCustomSpawnRules().get().blockLightLimit().isValueInRange(level.getBrightness(LightLayer.BLOCK, at))
                && rules.get().getCustomSpawnRules().get().skyLightLimit().isValueInRange(level.getBrightness(LightLayer.SKY, at));
    }

    // --- rewards ------------------------------------------------------------------------------------------------

    private void ejectReward(ServerLevel level, BlockPos pos) {
        if (this.rewardTable == null) {
            this.rewardTable = this.getConfig().pickReward(level.random);
        }
        if (this.rewardTable != null) {
            List<ItemStack> items = ChamberLoot.roll(level, this.rewardTable);
            for (ItemStack stack : items) {
                DefaultDispenseItemBehavior.spawnItem(level, stack, 2, Direction.UP, Vec3.atBottomCenterOf(pos).add(0.0D, 1.2D, 0.0D));
            }
            if (!items.isEmpty()) {
                TrialEvents.send(level, TrialEvents.EJECT_ITEM, pos, 0);
            }
        }
        this.players.remove(this.players.iterator().next());
        this.setChanged();
    }

    /** An ominous spawner lets potions and other things fall on the players and on its own mobs. */
    private void dropOminousItem(ServerLevel level, BlockPos pos) {
        if (level.getGameTime() < this.cooldownEndsAt) {
            return;
        }
        if (this.ominousItems == null) {
            this.ominousItems = new ArrayList<>();
            for (ItemStack stack : ChamberLoot.rollForArea(level, this.getConfig().itemsToDropWhenOminous, pos)) {
                for (int i = 0; i < stack.getCount(); i++) {
                    ItemStack one = stack.copy();
                    one.setCount(1);
                    this.ominousItems.add(one);
                }
            }
        }
        if (this.ominousItems.isEmpty()) {
            return;
        }
        double range = this.playerRange * this.playerRange;
        Vec3 center = Vec3.atCenterOf(pos);
        List<Entity> targets = new ArrayList<>();
        for (UUID id : this.players) {
            Player player = level.getPlayerByUUID(id);
            if (player != null && !player.isCreative() && !player.isSpectator() && player.isAlive() && player.distanceToSqr(center) <= range) {
                targets.add(player);
            }
        }
        if (targets.isEmpty()) {
            return;
        }
        if (level.random.nextBoolean()) {
            targets.clear();
            for (UUID id : this.mobs) {
                Entity mob = level.getEntity(id);
                if (mob != null && mob.isAlive() && mob.distanceToSqr(center) <= range) {
                    targets.add(mob);
                }
            }
            if (targets.isEmpty()) {
                return;
            }
        }
        Entity target = targets.get(level.random.nextInt(targets.size()));
        Vec3 from = target.position();
        BlockHitResult hit = level.clip(new ClipContext(from, from.add(0.0D, target.getBbHeight() + 2.0F + level.random.nextInt(4), 0.0D),
                ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, null));
        Vec3 above = Vec3.atCenterOf(hit.getBlockPos()).add(0.0D, -1.0D, 0.0D);
        BlockPos place = new BlockPos(above);
        if (!level.getBlockState(place).getCollisionShape(level, place).isEmpty()) {
            return;
        }
        OminousItemSpawner item = OminousItemSpawner.create(level, this.ominousItems.get(level.random.nextInt(this.ominousItems.size())).copy());
        item.moveTo(above);
        level.addFreshEntity(item);
        level.playSound(null, place, ModSounds.TRIAL_SPAWNER_SPAWN_ITEM_BEGIN.get(), SoundSource.BLOCKS, 1.0F,
                (level.random.nextFloat() - level.random.nextFloat()) * 0.2F + 1.0F);
        this.cooldownEndsAt = level.getGameTime() + TICKS_BETWEEN_OMINOUS_ITEMS;
    }

    // --- client -------------------------------------------------------------------------------------------------

    public static void clientTick(Level level, BlockPos pos, BlockState state, TrialSpawnerBlockEntity spawner) {
        RandomSource random = level.random;
        TrialSpawnerState now = state.getValue(TrialSpawnerBlock.STATE);
        boolean ominous = state.getValue(TrialSpawnerBlock.OMINOUS);
        switch (now) {
            case WAITING_FOR_PLAYERS, WAITING_FOR_REWARD_EJECTION, EJECTING_REWARD -> {
                if (random.nextInt(2) == 0) {
                    particle(level, near(pos, random, 0.9F), ominous ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.SMALL_FLAME);
                }
            }
            case ACTIVE -> {
                Vec3 at = near(pos, random, 1.0F);
                particle(level, at, ParticleTypes.SMOKE);
                particle(level, at, ominous ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.FLAME);
            }
            case COOLDOWN -> {
                if (random.nextInt(3) == 0) {
                    particle(level, near(pos, random, 0.9F), ParticleTypes.SMOKE);
                }
                if (level.getGameTime() % 20L == 0L) {
                    for (int i = random.nextInt(4) + 20; i > 0; i--) {
                        particle(level, Vec3.atCenterOf(pos).add(0.0D, 0.5D, 0.0D), ParticleTypes.SMOKE);
                    }
                }
            }
            default -> {
            }
        }
        if (now.showsMob()) {
            spawner.lastSpin = spawner.spin;
            spawner.spin = (spawner.spin + now.spinSpeed() / (Math.max(0L, spawner.nextMobAt - level.getGameTime()) + 200.0D)) % 360.0D;
            if (random.nextFloat() <= 0.02F) {
                Later.playLocalSound(level, pos, ominous ? ModSounds.TRIAL_SPAWNER_AMBIENT_OMINOUS.get() : ModSounds.TRIAL_SPAWNER_AMBIENT.get(), SoundSource.BLOCKS,
                        random.nextFloat() * 0.25F + 0.75F, random.nextFloat() + 0.5F, false);
            }
        }
    }

    private static Vec3 near(BlockPos pos, RandomSource random, float width) {
        return Vec3.atCenterOf(pos).add((random.nextFloat() - 0.5F) * width, (random.nextFloat() - 0.5F) * width, (random.nextFloat() - 0.5F) * width);
    }

    private static void particle(Level level, Vec3 at, ParticleOptions particle) {
        level.addParticle(particle, at.x, at.y, at.z, 0.0D, 0.0D, 0.0D);
    }

    /** The mob that turns inside, or null when the spawner shows none. */
    @Nullable
    public Entity getShownMob() {
        if (this.level == null || !this.getState().showsMob()) {
            return null;
        }
        if (this.shownMob == null && this.nextMob != null && this.nextMob.getCompound("entity").contains("id", Tag.TAG_STRING)) {
            this.shownMob = EntityType.loadEntityRecursive(this.nextMob.getCompound("entity"), this.level, Function.identity());
        }
        return this.shownMob;
    }

    public double getSpin(float partialTick) {
        return this.lastSpin + (this.spin - this.lastSpin) * partialTick;
    }

    // --- data ---------------------------------------------------------------------------------------------------

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        if (tag.contains("normal_config", Tag.TAG_COMPOUND) || tag.contains("ominous_config", Tag.TAG_COMPOUND) || tag.contains("mob_kind", Tag.TAG_STRING)) {
            this.normalTag = tag.contains("mob_kind", Tag.TAG_STRING) ? oldConfig(tag.getString("mob_kind")) : tag.getCompound("normal_config").copy();
            this.ominousTag = tag.getCompound("ominous_config").copy();
            this.normalConfig = new TrialSpawnerConfig(this.normalTag);
            this.ominousConfig = new TrialSpawnerConfig(this.normalTag.copy().merge(this.ominousTag));
        }
        this.cooldownLength = tag.contains("target_cooldown_length", Tag.TAG_ANY_NUMERIC) ? tag.getInt("target_cooldown_length") : 36000;
        this.playerRange = tag.contains("required_player_range", Tag.TAG_ANY_NUMERIC) ? tag.getInt("required_player_range") : 14;
        this.players.clear();
        this.mobs.clear();
        readIds(tag, "registered_players", this.players);
        readIds(tag, "current_mobs", this.mobs);
        this.cooldownEndsAt = tag.getLong("cooldown_ends_at");
        this.nextMobAt = tag.getLong("next_mob_spawns_at");
        this.spawned = tag.getInt("total_mobs_spawned");
        CompoundTag before = this.nextMob;
        this.nextMob = tag.contains("spawn_data", Tag.TAG_COMPOUND) ? tag.getCompound("spawn_data") : null;
        if (before != null && !before.equals(this.nextMob)) {
            this.shownMob = null;
        }
        this.rewardTable = tag.contains("ejecting_loot_table", Tag.TAG_STRING) ? new ResourceLocation(tag.getString("ejecting_loot_table")) : null;
    }

    /** The first versions of the mod wrote only the kind of the mob. */
    private static CompoundTag oldConfig(String kind) {
        CompoundTag entity = new CompoundTag();
        entity.putString("id", (kind.equals("breeze") || kind.equals("bogged") ? "onetwentyone:" : "minecraft:") + kind);
        CompoundTag data = new CompoundTag();
        data.put("entity", entity);
        CompoundTag entry = new CompoundTag();
        entry.put("data", data);
        entry.putInt("weight", 1);
        ListTag potentials = new ListTag();
        potentials.add(entry);
        CompoundTag config = new CompoundTag();
        config.put("spawn_potentials", potentials);
        return config;
    }

    private static void readIds(CompoundTag tag, String key, Set<UUID> ids) {
        for (Tag id : tag.getList(key, Tag.TAG_INT_ARRAY)) {
            ids.add(NbtUtils.loadUUID(id));
        }
    }

    private static void writeIds(CompoundTag tag, String key, Set<UUID> ids) {
        ListTag list = new ListTag();
        for (UUID id : ids) {
            list.add(NbtUtils.createUUID(id));
        }
        tag.put(key, list);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("normal_config", this.normalTag.copy());
        tag.put("ominous_config", this.ominousTag.copy());
        tag.putInt("target_cooldown_length", this.cooldownLength);
        tag.putInt("required_player_range", this.playerRange);
        writeIds(tag, "registered_players", this.players);
        writeIds(tag, "current_mobs", this.mobs);
        tag.putLong("cooldown_ends_at", this.cooldownEndsAt);
        tag.putLong("next_mob_spawns_at", this.nextMobAt);
        tag.putInt("total_mobs_spawned", this.spawned);
        if (this.nextMob != null) {
            tag.put("spawn_data", this.nextMob.copy());
        }
        if (this.rewardTable != null) {
            tag.putString("ejecting_loot_table", this.rewardTable.toString());
        }
    }

    @Override
    public CompoundTag getUpdateTag() {
        CompoundTag tag = new CompoundTag();
        tag.putLong("next_mob_spawns_at", this.nextMobAt);
        if (this.nextMob != null) {
            tag.put("spawn_data", this.nextMob.copy());
        }
        return tag;
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public boolean onlyOpCanSetNbt() {
        return true;
    }
}
