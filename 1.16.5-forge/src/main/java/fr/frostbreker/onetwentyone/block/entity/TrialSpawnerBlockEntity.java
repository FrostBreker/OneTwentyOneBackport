package fr.frostbreker.onetwentyone.block.entity;

import fr.frostbreker.onetwentyone.block.TrialSpawnerBlock;
import fr.frostbreker.onetwentyone.compat.Cliffs;
import fr.frostbreker.onetwentyone.compat.GameEvent;
import fr.frostbreker.onetwentyone.compat.SyncedTileEntity;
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
import net.minecraft.block.BlockState;
import net.minecraft.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityClassification;
import net.minecraft.entity.EntitySpawnPlacementRegistry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.nbt.INBT;
import net.minecraft.nbt.ListNBT;
import net.minecraft.nbt.NBTUtil;
import net.minecraft.particles.IParticleData;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.tileentity.ITickableTileEntity;
import net.minecraft.util.Direction;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.RayTraceContext;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.Difficulty;
import net.minecraft.world.GameRules;
import net.minecraft.world.LightType;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.common.util.Constants;
import net.minecraftforge.event.ForgeEventFactory;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;

public class TrialSpawnerBlockEntity extends SyncedTileEntity implements ITickableTileEntity {
    private static final int MOB_TRACKING_DISTANCE = 47;
    private static final int DELAY_BEFORE_REWARD = 40;
    private static final int DELAY_BETWEEN_REWARDS = 30;
    private static final int TICKS_BETWEEN_OMINOUS_ITEMS = 160;

    private CompoundNBT normalTag = new CompoundNBT();
    private CompoundNBT ominousTag = new CompoundNBT();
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
    private CompoundNBT nextMob;
    @Nullable
    private ResourceLocation rewardTable;

    @Nullable
    private List<ItemStack> ominousItems;
    @Nullable
    private Entity shownMob;
    private double spin;
    private double lastSpin;

    public TrialSpawnerBlockEntity() {
        super(ModBlockEntities.TRIAL_SPAWNER.get());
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
        CompoundNBT entity = new CompoundNBT();
        entity.putString("id", Registry.ENTITY_TYPE.getKey(type).toString());
        CompoundNBT data = this.nextMob == null ? new CompoundNBT() : this.nextMob.copy();
        data.put("entity", entity);
        this.nextMob = data;
        TrialSpawnerConfig.changed(this);
    }

    /** What comes out next, chosen now if nothing is chosen yet. Empty when the spawner has no mob. */
    private CompoundNBT nextMob(Random random) {
        if (this.nextMob == null) {
            CompoundNBT picked = this.getConfig().pickMob(random);
            this.nextMob = picked == null ? new CompoundNBT() : picked.copy();
            TrialSpawnerConfig.changed(this);
        }
        return this.nextMob;
    }

    private boolean hasMob(Random random) {
        return this.nextMob(random).getCompound("entity").contains("id", Constants.NBT.TAG_STRING) || this.getConfig().hasMobs();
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

    @Override
    public void tick() {
        if (this.level.isClientSide) {
            clientTick(this.level, this.worldPosition, this.getBlockState(), this);
        } else {
            serverTick(this.level, this.worldPosition, this.getBlockState(), this);
        }
    }

    public static void serverTick(World level, BlockPos pos, BlockState state, TrialSpawnerBlockEntity spawner) {
        if (WorldRules.allows(level, WorldRules.SPAWNERS)) {
            spawner.tick((ServerWorld) level, pos);
        }
    }

    private void tick(ServerWorld level, BlockPos pos) {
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

    private boolean isLost(ServerWorld level, UUID id) {
        Entity mob = level.getEntity(id);
        return mob == null || !mob.isAlive() || mob.level != level || mob.blockPosition().distSqr(this.worldPosition) > MOB_TRACKING_DISTANCE * MOB_TRACKING_DISTANCE;
    }

    private TrialSpawnerState nextState(ServerWorld level, BlockPos pos, TrialSpawnerState state) {
        long time = level.getGameTime();
        switch (state) {
            case INACTIVE:
                return this.nextMob(level.random).getCompound("entity").contains("id", Constants.NBT.TAG_STRING) ? TrialSpawnerState.WAITING_FOR_PLAYERS : state;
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
                level.playSound(null, pos, ModSounds.TRIAL_SPAWNER_OPEN_SHUTTER.get(), SoundCategory.BLOCKS, 1.0F, 1.0F);
                return TrialSpawnerState.EJECTING_REWARD;
            case EJECTING_REWARD:
                if ((time - (this.cooldownEndsAt - this.cooldownLength)) % DELAY_BETWEEN_REWARDS != 0L) {
                    return state;
                }
                if (this.players.isEmpty()) {
                    level.playSound(null, pos, ModSounds.TRIAL_SPAWNER_CLOSE_SHUTTER.get(), SoundCategory.BLOCKS, 1.0F, 1.0F);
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

    private static boolean canFight(ServerWorld level) {
        return level.getDifficulty() != Difficulty.PEACEFUL && level.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING);
    }

    private TrialSpawnerState fight(ServerWorld level, BlockPos pos) {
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
                CompoundNBT next = config.pickMob(level.random);
                if (next != null) {
                    this.nextMob = next.copy();
                }
                TrialSpawnerConfig.changed(this);
            }
        }
        return TrialSpawnerState.ACTIVE;
    }

    // --- players ------------------------------------------------------------------------------------------------

    private List<ServerPlayerEntity> playersInRange(ServerWorld level, BlockPos pos, boolean inSight) {
        return level.getPlayers(player -> player.blockPosition().closerThan(pos, this.playerRange) && !player.isCreative() && !player.isSpectator()
                && (!inSight || inSight(level, Vector3d.atCenterOf(pos), player.getEyePosition(1.0F))));
    }

    private static boolean inSight(World level, Vector3d center, Vector3d from) {
        BlockRayTraceResult hit = level.clip(new RayTraceContext(from, center, RayTraceContext.BlockMode.VISUAL, RayTraceContext.FluidMode.NONE, null));
        return hit.getType() == RayTraceResult.Type.MISS || hit.getBlockPos().equals(new BlockPos(center));
    }

    /** Looks for new players once per second. A player with an omen makes the spawner ominous, even while it rests. */
    private void detectPlayers(ServerWorld level, BlockPos pos) {
        if ((pos.asLong() + level.getGameTime()) % 20L != 0L || this.getState() == TrialSpawnerState.COOLDOWN && this.isOminous()) {
            return;
        }
        List<ServerPlayerEntity> seen = this.playersInRange(level, pos, true);
        boolean turned = false;
        if (!this.isOminous()) {
            PlayerEntity bearer = this.omenBearer(seen);
            if (bearer != null) {
                EffectInstance omen = bearer.getEffect(Effects.BAD_OMEN);
                if (omen != null && !bearer.hasEffect(ModEffects.TRIAL_OMEN.get())) {
                    bearer.removeEffect(Effects.BAD_OMEN);
                    bearer.addEffect(new EffectInstance(ModEffects.TRIAL_OMEN.get(), 18000 * (omen.getAmplifier() + 1), 0));
                }
                TrialEvents.send(level, TrialEvents.BECOME_OMINOUS, new BlockPos(bearer.getEyePosition(1.0F)), 0);
                this.becomeOminous(level, pos);
                turned = true;
            }
        }
        if (this.getState() == TrialSpawnerState.COOLDOWN && !turned) {
            return;
        }
        boolean added = false;
        for (ServerPlayerEntity player : this.players.isEmpty() ? seen : this.playersInRange(level, pos, false)) {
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
    private PlayerEntity omenBearer(List<ServerPlayerEntity> seen) {
        PlayerEntity bad = null;
        for (PlayerEntity player : seen) {
            if (player.hasEffect(ModEffects.TRIAL_OMEN.get())) {
                return player;
            }
            if (player.hasEffect(Effects.BAD_OMEN)) {
                bad = player;
            }
        }
        return bad;
    }

    private void becomeOminous(ServerWorld level, BlockPos pos) {
        level.setBlock(pos, this.getBlockState().setValue(TrialSpawnerBlock.OMINOUS, true), 3);
        TrialEvents.send(level, TrialEvents.BECOME_OMINOUS, pos, 1);
        for (UUID id : this.mobs) {
            Entity mob = level.getEntity(id);
            if (mob != null) {
                TrialEvents.send(level, TrialEvents.SPAWN_MOB_AT, mob.blockPosition(), 0);
                mob.remove();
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
    private Entity spawnMob(ServerWorld level, BlockPos pos) {
        Random random = level.random;
        CompoundNBT data = this.nextMob(random);
        CompoundNBT entityTag = data.getCompound("entity");
        Optional<EntityType<?>> type = EntityType.by(entityTag);
        if (!type.isPresent()) {
            return null;
        }
        int range = this.getConfig().spawnRange;
        ListNBT place = entityTag.getList("Pos", Constants.NBT.TAG_DOUBLE);
        double x = place.size() >= 1 ? place.getDouble(0) : pos.getX() + (random.nextDouble() - random.nextDouble()) * range + 0.5D;
        double y = place.size() >= 2 ? place.getDouble(1) : pos.getY() + random.nextInt(3) - 1;
        double z = place.size() >= 3 ? place.getDouble(2) : pos.getZ() + (random.nextDouble() - random.nextDouble()) * range + 0.5D;
        BlockPos at = new BlockPos(x, y, z);
        if (!level.noCollision(type.get().getAABB(x, y, z)) || !inSight(level, Vector3d.atCenterOf(pos), new Vector3d(x, y, z)) || !fits(level, type.get(), at, data)) {
            return null;
        }
        Entity entity = EntityType.loadEntityRecursive(entityTag, level, loaded -> {
            loaded.moveTo(x, y, z, random.nextFloat() * 360.0F, 0.0F);
            return loaded;
        });
        if (entity == null) {
            return null;
        }
        if (entity instanceof MobEntity mob) {
            if (!mob.checkSpawnObstruction(level)) {
                return null;
            }
            if (entityTag.size() == 1 && !ForgeEventFactory.doSpecialSpawn(mob, level, (float) x, (float) y, (float) z, null, SpawnReason.SPAWNER)) {
                mob.finalizeSpawn(level, level.getCurrentDifficultyAt(at), SpawnReason.SPAWNER, null, null);
            }
            mob.setPersistenceRequired();
            if (data.contains("equipment", Constants.NBT.TAG_COMPOUND)) {
                CompoundNBT equipment = data.getCompound("equipment");
                ChamberLoot.equip(level, mob, new ResourceLocation(equipment.getString("loot_table")), equipment.getFloat("slot_drop_chances"));
            }
        }
        if (!level.tryAddFreshEntityWithPassengers(entity)) {
            return null;
        }
        int flame = this.isOminous() ? 1 : 0;
        TrialEvents.send(level, TrialEvents.SPAWN_MOB, pos, flame);
        TrialEvents.send(level, TrialEvents.SPAWN_MOB_AT, at, flame);
        GameEvent.post(level, entity, GameEvent.ENTITY_PLACE, at);
        return entity;
    }

    /** Monsters come at any light. */
    private static boolean fits(ServerWorld level, EntityType<?> type, BlockPos at, CompoundNBT data) {
        if (type.getCategory() != EntityClassification.MONSTER && !EntitySpawnPlacementRegistry.checkSpawnRules(type, level, SpawnReason.SPAWNER, at, level.random)) {
            return false;
        }
        if (!data.contains("custom_spawn_rules", Constants.NBT.TAG_COMPOUND)) {
            return true;
        }
        CompoundNBT rules = data.getCompound("custom_spawn_rules");
        return isInRange(rules, "block_light_limit", level.getBrightness(LightType.BLOCK, at))
                && isInRange(rules, "sky_light_limit", level.getBrightness(LightType.SKY, at));
    }

    /** A limit is one number or two bounds. */
    private static boolean isInRange(CompoundNBT rules, String key, int light) {
        if (rules.contains(key, Constants.NBT.TAG_ANY_NUMERIC)) {
            return light == rules.getInt(key);
        }
        CompoundNBT bounds = rules.getCompound(key);
        return light >= bounds.getInt("min_inclusive") && (!bounds.contains("max_inclusive") || light <= bounds.getInt("max_inclusive"));
    }

    // --- rewards ------------------------------------------------------------------------------------------------

    private void ejectReward(ServerWorld level, BlockPos pos) {
        if (this.rewardTable == null) {
            this.rewardTable = this.getConfig().pickReward(level.random);
        }
        if (this.rewardTable != null) {
            List<ItemStack> items = ChamberLoot.roll(level, this.rewardTable);
            for (ItemStack stack : items) {
                DefaultDispenseItemBehavior.spawnItem(level, stack, 2, Direction.UP, Vector3d.atBottomCenterOf(pos).add(0.0D, 1.2D, 0.0D));
            }
            if (!items.isEmpty()) {
                TrialEvents.send(level, TrialEvents.EJECT_ITEM, pos, 0);
            }
        }
        this.players.remove(this.players.iterator().next());
        this.setChanged();
    }

    /** An ominous spawner lets potions and other things fall on the players and on its own mobs. */
    private void dropOminousItem(ServerWorld level, BlockPos pos) {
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
        Vector3d center = Vector3d.atCenterOf(pos);
        List<Entity> targets = new ArrayList<>();
        for (UUID id : this.players) {
            PlayerEntity player = level.getPlayerByUUID(id);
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
        Vector3d from = target.position();
        BlockRayTraceResult hit = level.clip(new RayTraceContext(from, from.add(0.0D, target.getBbHeight() + 2.0F + level.random.nextInt(4), 0.0D),
                RayTraceContext.BlockMode.VISUAL, RayTraceContext.FluidMode.NONE, null));
        Vector3d above = Vector3d.atCenterOf(hit.getBlockPos()).add(0.0D, -1.0D, 0.0D);
        BlockPos place = new BlockPos(above);
        if (!level.getBlockState(place).getCollisionShape(level, place).isEmpty()) {
            return;
        }
        OminousItemSpawner item = OminousItemSpawner.create(level, this.ominousItems.get(level.random.nextInt(this.ominousItems.size())).copy());
        item.moveTo(above);
        level.addFreshEntity(item);
        level.playSound(null, place, ModSounds.TRIAL_SPAWNER_SPAWN_ITEM_BEGIN.get(), SoundCategory.BLOCKS, 1.0F,
                (level.random.nextFloat() - level.random.nextFloat()) * 0.2F + 1.0F);
        this.cooldownEndsAt = level.getGameTime() + TICKS_BETWEEN_OMINOUS_ITEMS;
    }

    // --- client -------------------------------------------------------------------------------------------------

    public static void clientTick(World level, BlockPos pos, BlockState state, TrialSpawnerBlockEntity spawner) {
        Random random = level.random;
        TrialSpawnerState now = state.getValue(TrialSpawnerBlock.STATE);
        boolean ominous = state.getValue(TrialSpawnerBlock.OMINOUS);
        switch (now) {
            case WAITING_FOR_PLAYERS, WAITING_FOR_REWARD_EJECTION, EJECTING_REWARD -> {
                if (random.nextInt(2) == 0) {
                    particle(level, near(pos, random, 0.9F), ominous ? ParticleTypes.SOUL_FIRE_FLAME : Cliffs.particle("small_flame", ParticleTypes.FLAME));
                }
            }
            case ACTIVE -> {
                Vector3d at = near(pos, random, 1.0F);
                particle(level, at, ParticleTypes.SMOKE);
                particle(level, at, ominous ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.FLAME);
            }
            case COOLDOWN -> {
                if (random.nextInt(3) == 0) {
                    particle(level, near(pos, random, 0.9F), ParticleTypes.SMOKE);
                }
                if (level.getGameTime() % 20L == 0L) {
                    for (int i = random.nextInt(4) + 20; i > 0; i--) {
                        particle(level, Vector3d.atCenterOf(pos).add(0.0D, 0.5D, 0.0D), ParticleTypes.SMOKE);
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
                Later.playLocalSound(level, pos, ominous ? ModSounds.TRIAL_SPAWNER_AMBIENT_OMINOUS.get() : ModSounds.TRIAL_SPAWNER_AMBIENT.get(), SoundCategory.BLOCKS,
                        random.nextFloat() * 0.25F + 0.75F, random.nextFloat() + 0.5F, false);
            }
        }
    }

    private static Vector3d near(BlockPos pos, Random random, float width) {
        return Vector3d.atCenterOf(pos).add((random.nextFloat() - 0.5F) * width, (random.nextFloat() - 0.5F) * width, (random.nextFloat() - 0.5F) * width);
    }

    private static void particle(World level, Vector3d at, IParticleData particle) {
        level.addParticle(particle, at.x, at.y, at.z, 0.0D, 0.0D, 0.0D);
    }

    /** The mob that turns inside, or null when the spawner shows none. */
    @Nullable
    public Entity getShownMob() {
        if (this.level == null || !this.getState().showsMob()) {
            return null;
        }
        if (this.shownMob == null && this.nextMob != null && this.nextMob.getCompound("entity").contains("id", Constants.NBT.TAG_STRING)) {
            this.shownMob = EntityType.loadEntityRecursive(this.nextMob.getCompound("entity"), this.level, Function.identity());
        }
        return this.shownMob;
    }

    public double getSpin(float partialTick) {
        return this.lastSpin + (this.spin - this.lastSpin) * partialTick;
    }

    // --- data ---------------------------------------------------------------------------------------------------

    @Override
    public void load(BlockState state, CompoundNBT tag) {
        super.load(state, tag);
        if (tag.contains("normal_config", Constants.NBT.TAG_COMPOUND) || tag.contains("ominous_config", Constants.NBT.TAG_COMPOUND) || tag.contains("mob_kind", Constants.NBT.TAG_STRING)) {
            this.normalTag = tag.contains("mob_kind", Constants.NBT.TAG_STRING) ? oldConfig(tag.getString("mob_kind")) : tag.getCompound("normal_config").copy();
            this.ominousTag = tag.getCompound("ominous_config").copy();
            this.normalConfig = new TrialSpawnerConfig(this.normalTag);
            this.ominousConfig = new TrialSpawnerConfig(this.normalTag.copy().merge(this.ominousTag));
        }
        this.cooldownLength = tag.contains("target_cooldown_length", Constants.NBT.TAG_ANY_NUMERIC) ? tag.getInt("target_cooldown_length") : 36000;
        this.playerRange = tag.contains("required_player_range", Constants.NBT.TAG_ANY_NUMERIC) ? tag.getInt("required_player_range") : 14;
        this.players.clear();
        this.mobs.clear();
        readIds(tag, "registered_players", this.players);
        readIds(tag, "current_mobs", this.mobs);
        this.cooldownEndsAt = tag.getLong("cooldown_ends_at");
        this.nextMobAt = tag.getLong("next_mob_spawns_at");
        this.spawned = tag.getInt("total_mobs_spawned");
        CompoundNBT before = this.nextMob;
        this.nextMob = tag.contains("spawn_data", Constants.NBT.TAG_COMPOUND) ? tag.getCompound("spawn_data") : null;
        if (before != null && !before.equals(this.nextMob)) {
            this.shownMob = null;
        }
        this.rewardTable = tag.contains("ejecting_loot_table", Constants.NBT.TAG_STRING) ? new ResourceLocation(tag.getString("ejecting_loot_table")) : null;
    }

    /** The first versions of the mod wrote only the kind of the mob. */
    private static CompoundNBT oldConfig(String kind) {
        CompoundNBT entity = new CompoundNBT();
        entity.putString("id", (kind.equals("breeze") || kind.equals("bogged") ? "onetwentyone:" : "minecraft:") + kind);
        CompoundNBT data = new CompoundNBT();
        data.put("entity", entity);
        CompoundNBT entry = new CompoundNBT();
        entry.put("data", data);
        entry.putInt("weight", 1);
        ListNBT potentials = new ListNBT();
        potentials.add(entry);
        CompoundNBT config = new CompoundNBT();
        config.put("spawn_potentials", potentials);
        return config;
    }

    private static void readIds(CompoundNBT tag, String key, Set<UUID> ids) {
        for (INBT id : tag.getList(key, Constants.NBT.TAG_INT_ARRAY)) {
            ids.add(NBTUtil.loadUUID(id));
        }
    }

    private static void writeIds(CompoundNBT tag, String key, Set<UUID> ids) {
        ListNBT list = new ListNBT();
        for (UUID id : ids) {
            list.add(NBTUtil.createUUID(id));
        }
        tag.put(key, list);
    }

    @Override
    public CompoundNBT save(CompoundNBT tag) {
        super.save(tag);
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
        return tag;
    }

    @Override
    public CompoundNBT getUpdateTag() {
        CompoundNBT tag = new CompoundNBT();
        tag.putLong("next_mob_spawns_at", this.nextMobAt);
        if (this.nextMob != null) {
            tag.put("spawn_data", this.nextMob.copy());
        }
        return tag;
    }

    @Override
    public boolean onlyOpCanSetNbt() {
        return true;
    }
}
