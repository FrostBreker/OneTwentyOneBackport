package fr.frostbreker.onetwentyone.block.entity;

import fr.frostbreker.onetwentyone.block.TrialSpawnerBlock;
import fr.frostbreker.onetwentyone.common.compat.C;
import fr.frostbreker.onetwentyone.common.compat.ParticleType;
import fr.frostbreker.onetwentyone.common.compat.ParticleTypes;
import fr.frostbreker.onetwentyone.common.compat.RayTraceContext;
import fr.frostbreker.onetwentyone.compat.GameEvent;
import fr.frostbreker.onetwentyone.compat.SyncedTileEntity;
import fr.frostbreker.onetwentyone.entity.OminousItemSpawner;
import fr.frostbreker.onetwentyone.init.ModEffects;
import fr.frostbreker.onetwentyone.init.ModParticles;
import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.rule.WorldRules;
import fr.frostbreker.onetwentyone.trial.ChamberLoot;
import fr.frostbreker.onetwentyone.trial.TrialEvents;
import fr.frostbreker.onetwentyone.trial.TrialSpawnerConfig;
import fr.frostbreker.onetwentyone.trial.TrialSpawnerState;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTUtil;
import net.minecraft.potion.PotionEffect;
import net.minecraft.tileentity.MobSpawnerBaseLogic;
import net.minecraft.util.ITickable;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.chunk.storage.AnvilChunkLoader;
import net.minecraftforge.common.util.Constants;
import net.minecraftforge.event.ForgeEventFactory;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.UUID;

public class TrialSpawnerBlockEntity extends SyncedTileEntity implements ITickable {
    private static final int MOB_TRACKING_DISTANCE = 47;
    private static final int DELAY_BEFORE_REWARD = 40;
    private static final int DELAY_BETWEEN_REWARDS = 30;
    private static final int TICKS_BETWEEN_OMINOUS_ITEMS = 160;

    private NBTTagCompound normalTag = new NBTTagCompound();
    private NBTTagCompound ominousTag = new NBTTagCompound();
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
    private NBTTagCompound nextMob;
    @Nullable
    private ResourceLocation rewardTable;

    @Nullable
    private List<ItemStack> ominousItems;
    @Nullable
    private Entity shownMob;
    private double spin;
    private double lastSpin;

    public TrialSpawnerBlockEntity() {
        super();
    }

    // --- state --------------------------------------------------------------------------------------------------

    public TrialSpawnerState getState() {
        return C.stateOf(this).getValue(TrialSpawnerBlock.STATE);
    }

    public boolean isOminous() {
        return C.stateOf(this).getValue(TrialSpawnerBlock.OMINOUS);
    }

    public TrialSpawnerConfig getConfig() {
        return this.isOminous() ? this.ominousConfig : this.normalConfig;
    }

    /** The mob of both fights. */
    public void setMob(ResourceLocation mob) {
        NBTTagCompound entity = new NBTTagCompound();
        entity.setString("id", mob.toString());
        NBTTagCompound data = this.nextMob == null ? new NBTTagCompound() : this.nextMob.copy();
        data.setTag("entity", entity);
        this.nextMob = data;
        TrialSpawnerConfig.changed(this);
    }

    /** What comes out next, chosen now if nothing is chosen yet. Empty when the spawner has no mob. */
    private NBTTagCompound nextMob(Random random) {
        if (this.nextMob == null) {
            NBTTagCompound picked = this.getConfig().pickMob(random);
            this.nextMob = picked == null ? new NBTTagCompound() : picked.copy();
            TrialSpawnerConfig.changed(this);
        }
        return this.nextMob;
    }

    private boolean hasMob(Random random) {
        return this.nextMob(random).getCompoundTag("entity").hasKey("id", Constants.NBT.TAG_STRING) || this.getConfig().hasMobs();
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
    public void update() {
        if (!C.isStillOn(this, TrialSpawnerBlock.class)) {
            return;
        }
        if (this.world.isRemote) {
            clientTick(this.world, this.pos, C.stateOf(this), this);
        } else {
            serverTick(this.world, this.pos, C.stateOf(this), this);
        }
    }

    public static void serverTick(World level, BlockPos pos, IBlockState state, TrialSpawnerBlockEntity spawner) {
        if (WorldRules.allows(level, WorldRules.SPAWNERS)) {
            spawner.tick((WorldServer) level, pos);
        }
    }

    private void tick(WorldServer level, BlockPos pos) {
        if (this.mobs.removeIf(id -> this.isLost(level, id))) {
            this.nextMobAt = level.getTotalWorldTime() + this.getConfig().ticksBetweenSpawn;
        }
        TrialSpawnerState state = this.getState();
        TrialSpawnerState next = this.nextState(level, pos, state);
        if (next != state) {
            this.markDirty();
            level.setBlockState(pos, C.stateOf(this).withProperty(TrialSpawnerBlock.STATE, next));
        }
    }

    private boolean isLost(WorldServer level, UUID id) {
        Entity mob = level.getEntityFromUuid(id);
        return mob == null || !mob.isEntityAlive() || mob.world != level || mob.getDistanceSq(this.pos) > MOB_TRACKING_DISTANCE * MOB_TRACKING_DISTANCE;
    }

    private TrialSpawnerState nextState(WorldServer level, BlockPos pos, TrialSpawnerState state) {
        long time = level.getTotalWorldTime();
        switch (state) {
            case INACTIVE:
                return this.nextMob(level.rand).getCompoundTag("entity").hasKey("id", Constants.NBT.TAG_STRING) ? TrialSpawnerState.WAITING_FOR_PLAYERS : state;
            case WAITING_FOR_PLAYERS:
                if (!canFight(level)) {
                    this.reset();
                    return state;
                }
                if (!this.hasMob(level.rand)) {
                    return TrialSpawnerState.INACTIVE;
                }
                this.detectPlayers(level, pos);
                return this.players.isEmpty() ? state : TrialSpawnerState.ACTIVE;
            case ACTIVE:
                if (!canFight(level)) {
                    this.reset();
                    return TrialSpawnerState.WAITING_FOR_PLAYERS;
                }
                return this.hasMob(level.rand) ? this.fight(level, pos) : TrialSpawnerState.INACTIVE;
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
                level.setBlockState(pos, C.stateOf(this).withProperty(TrialSpawnerBlock.OMINOUS, false), 3);
                this.reset();
                return TrialSpawnerState.WAITING_FOR_PLAYERS;
        }
    }

    private static boolean canFight(WorldServer level) {
        return level.getDifficulty() != EnumDifficulty.PEACEFUL && level.getGameRules().getBoolean("doMobSpawning");
    }

    private TrialSpawnerState fight(WorldServer level, BlockPos pos) {
        TrialSpawnerConfig config = this.getConfig();
        int more = Math.max(0, this.players.size() - 1);
        this.detectPlayers(level, pos);
        if (this.isOminous()) {
            this.dropOminousItem(level, pos);
        }
        long time = level.getTotalWorldTime();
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
                this.mobs.add(mob.getUniqueID());
                this.spawned++;
                this.nextMobAt = time + config.ticksBetweenSpawn;
                NBTTagCompound next = config.pickMob(level.rand);
                if (next != null) {
                    this.nextMob = next.copy();
                }
                TrialSpawnerConfig.changed(this);
            }
        }
        return TrialSpawnerState.ACTIVE;
    }

    // --- players ------------------------------------------------------------------------------------------------

    private List<EntityPlayerMP> playersInRange(WorldServer level, BlockPos pos, boolean inSight) {
        return level.getPlayers(EntityPlayerMP.class, player -> C.closerThan(player.getPosition(), pos, this.playerRange) && !player.isCreative() && !player.isSpectator()
                && (!inSight || inSight(level, C.atCenterOf(pos), player.getPositionEyes(1.0F))));
    }

    private static boolean inSight(World level, Vec3d center, Vec3d from) {
        RayTraceResult hit = RayTraceContext.clip(level, new RayTraceContext(from, center, RayTraceContext.BlockMode.VISUAL, RayTraceContext.FluidMode.NONE, null));
        return hit == null || hit.getBlockPos().equals(new BlockPos(center));
    }

    /** Looks for new players once per second. A player with an omen makes the spawner ominous, even while it rests. */
    private void detectPlayers(WorldServer level, BlockPos pos) {
        if ((pos.toLong() + level.getTotalWorldTime()) % 20L != 0L || this.getState() == TrialSpawnerState.COOLDOWN && this.isOminous()) {
            return;
        }
        List<EntityPlayerMP> seen = this.playersInRange(level, pos, true);
        boolean turned = false;
        if (!this.isOminous()) {
            EntityPlayer bearer = this.omenBearer(seen);
            if (bearer != null) {
                PotionEffect omen = bearer.getActivePotionEffect(ModEffects.BAD_OMEN.get());
                if (omen != null && !bearer.isPotionActive(ModEffects.TRIAL_OMEN.get())) {
                    bearer.removePotionEffect(ModEffects.BAD_OMEN.get());
                    bearer.addPotionEffect(new PotionEffect(ModEffects.TRIAL_OMEN.get(), 18000 * (omen.getAmplifier() + 1), 0));
                }
                TrialEvents.send(level, TrialEvents.BECOME_OMINOUS, new BlockPos(bearer.getPositionEyes(1.0F)), 0);
                this.becomeOminous(level, pos);
                turned = true;
            }
        }
        if (this.getState() == TrialSpawnerState.COOLDOWN && !turned) {
            return;
        }
        boolean added = false;
        for (EntityPlayerMP player : this.players.isEmpty() ? seen : this.playersInRange(level, pos, false)) {
            added |= this.players.add(player.getUniqueID());
        }
        if (added) {
            this.nextMobAt = Math.max(level.getTotalWorldTime() + 40L, this.nextMobAt);
            if (!turned) {
                TrialEvents.send(level, this.isOminous() ? TrialEvents.DETECT_PLAYER_OMINOUS : TrialEvents.DETECT_PLAYER, pos, this.players.size());
            }
        }
    }

    @Nullable
    private EntityPlayer omenBearer(List<EntityPlayerMP> seen) {
        EntityPlayer bad = null;
        for (EntityPlayer player : seen) {
            if (player.isPotionActive(ModEffects.TRIAL_OMEN.get())) {
                return player;
            }
            if (player.isPotionActive(ModEffects.BAD_OMEN.get())) {
                bad = player;
            }
        }
        return bad;
    }

    private void becomeOminous(WorldServer level, BlockPos pos) {
        level.setBlockState(pos, C.stateOf(this).withProperty(TrialSpawnerBlock.OMINOUS, true), 3);
        TrialEvents.send(level, TrialEvents.BECOME_OMINOUS, pos, 1);
        for (UUID id : this.mobs) {
            Entity mob = level.getEntityFromUuid(id);
            if (mob != null) {
                TrialEvents.send(level, TrialEvents.SPAWN_MOB_AT, mob.getPosition(), 0);
                mob.setDead();
            }
        }
        if (this.ominousConfig.hasMobs()) {
            this.nextMob = null;
        }
        this.spawned = 0;
        this.mobs.clear();
        this.nextMobAt = level.getTotalWorldTime() + this.ominousConfig.ticksBetweenSpawn;
        this.cooldownEndsAt = level.getTotalWorldTime() + TICKS_BETWEEN_OMINOUS_ITEMS;
        TrialSpawnerConfig.changed(this);
    }

    // --- mobs ---------------------------------------------------------------------------------------------------

    @Nullable
    private Entity spawnMob(WorldServer level, BlockPos pos) {
        Random random = level.rand;
        NBTTagCompound data = this.nextMob(random);
        NBTTagCompound entityTag = data.getCompoundTag("entity");
        if (!EntityList.isRegistered(new ResourceLocation(entityTag.getString("id")))) {
            return null;
        }
        int range = this.getConfig().spawnRange;
        NBTTagList place = entityTag.getTagList("Pos", Constants.NBT.TAG_DOUBLE);
        double x = place.tagCount() >= 1 ? place.getDoubleAt(0) : pos.getX() + (random.nextDouble() - random.nextDouble()) * range + 0.5D;
        double y = place.tagCount() >= 2 ? place.getDoubleAt(1) : pos.getY() + random.nextInt(3) - 1;
        double z = place.tagCount() >= 3 ? place.getDoubleAt(2) : pos.getZ() + (random.nextDouble() - random.nextDouble()) * range + 0.5D;
        BlockPos at = new BlockPos(x, y, z);
        if (!inSight(level, C.atCenterOf(pos), new Vec3d(x, y, z))) {
            return null;
        }
        Entity entity = AnvilChunkLoader.readWorldEntityPos(entityTag, level, x, y, z, false);
        if (entity == null) {
            return null;
        }
        entity.setLocationAndAngles(x, y, z, random.nextFloat() * 360.0F, 0.0F);
        if (!level.getCollisionBoxes(entity, entity.getEntityBoundingBox()).isEmpty() || !fits(level, entity, at, data)) {
            return null;
        }
        if (entity instanceof EntityLiving mob) {
            if (!mob.isNotColliding()) {
                return null;
            }
            if (entityTag.getSize() == 1 && !ForgeEventFactory.doSpecialSpawn(mob, level, (float) x, (float) y, (float) z, this.spawnerLogic())) {
                mob.onInitialSpawn(level.getDifficultyForLocation(at), null);
            }
            mob.enablePersistence();
            if (data.hasKey("equipment", Constants.NBT.TAG_COMPOUND)) {
                NBTTagCompound equipment = data.getCompoundTag("equipment");
                ChamberLoot.equip(level, mob, new ResourceLocation(equipment.getString("loot_table")), equipment.getFloat("slot_drop_chances"));
            }
        }
        AnvilChunkLoader.spawnEntity(entity, level);
        int flame = this.isOminous() ? 1 : 0;
        TrialEvents.send(level, TrialEvents.SPAWN_MOB, pos, flame);
        TrialEvents.send(level, TrialEvents.SPAWN_MOB_AT, at, flame);
        GameEvent.post(level, entity, GameEvent.ENTITY_PLACE, at);
        return entity;
    }

    /** Tells other mods that the mob comes from a spawner. */
    private MobSpawnerBaseLogic spawnerLogic() {
        return new MobSpawnerBaseLogic() {
            @Override
            public void broadcastEvent(int id) {
            }

            @Override
            public World getSpawnerWorld() {
                return TrialSpawnerBlockEntity.this.world;
            }

            @Override
            public BlockPos getSpawnerPosition() {
                return TrialSpawnerBlockEntity.this.pos;
            }
        };
    }

    /** Monsters come at any light. */
    private static boolean fits(WorldServer level, Entity entity, BlockPos at, NBTTagCompound data) {
        if (!(entity instanceof IMob) && entity instanceof EntityLiving mob && !mob.getCanSpawnHere()) {
            return false;
        }
        if (!data.hasKey("custom_spawn_rules", Constants.NBT.TAG_COMPOUND)) {
            return true;
        }
        NBTTagCompound rules = data.getCompoundTag("custom_spawn_rules");
        return isInRange(rules, "block_light_limit", level.getLightFor(EnumSkyBlock.BLOCK, at))
                && isInRange(rules, "sky_light_limit", level.getLightFor(EnumSkyBlock.SKY, at));
    }

    /** A limit is one number or two bounds. */
    private static boolean isInRange(NBTTagCompound rules, String key, int light) {
        if (rules.hasKey(key, Constants.NBT.TAG_ANY_NUMERIC)) {
            return light == rules.getInteger(key);
        }
        NBTTagCompound bounds = rules.getCompoundTag(key);
        return light >= bounds.getInteger("min_inclusive") && (!bounds.hasKey("max_inclusive") || light <= bounds.getInteger("max_inclusive"));
    }

    // --- rewards ------------------------------------------------------------------------------------------------

    private void ejectReward(WorldServer level, BlockPos pos) {
        if (this.rewardTable == null) {
            this.rewardTable = this.getConfig().pickReward(level.rand);
        }
        if (this.rewardTable != null) {
            List<ItemStack> items = ChamberLoot.roll(level, this.rewardTable);
            for (ItemStack stack : items) {
                Later.eject(level, stack, C.atBottomCenterOf(pos).add(0.0D, 1.2D, 0.0D));
            }
            if (!items.isEmpty()) {
                TrialEvents.send(level, TrialEvents.EJECT_ITEM, pos, 0);
            }
        }
        this.players.remove(this.players.iterator().next());
        this.markDirty();
    }

    /** An ominous spawner lets potions and other things fall on the players and on its own mobs. */
    private void dropOminousItem(WorldServer level, BlockPos pos) {
        if (level.getTotalWorldTime() < this.cooldownEndsAt) {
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
        Vec3d center = C.atCenterOf(pos);
        List<Entity> targets = new ArrayList<>();
        for (UUID id : this.players) {
            EntityPlayer player = level.getPlayerEntityByUUID(id);
            if (player != null && !player.isCreative() && !player.isSpectator() && player.isEntityAlive() && C.distanceToSqr(player, center) <= range) {
                targets.add(player);
            }
        }
        if (targets.isEmpty()) {
            return;
        }
        if (level.rand.nextBoolean()) {
            targets.clear();
            for (UUID id : this.mobs) {
                Entity mob = level.getEntityFromUuid(id);
                if (mob != null && mob.isEntityAlive() && C.distanceToSqr(mob, center) <= range) {
                    targets.add(mob);
                }
            }
            if (targets.isEmpty()) {
                return;
            }
        }
        Entity target = targets.get(level.rand.nextInt(targets.size()));
        Vec3d from = target.getPositionVector();
        Vec3d to = from.add(0.0D, target.height + 2.0F + level.rand.nextInt(4), 0.0D);
        RayTraceResult hit = RayTraceContext.clip(level, new RayTraceContext(from, to,
                RayTraceContext.BlockMode.VISUAL, RayTraceContext.FluidMode.NONE, null));
        Vec3d above = C.atCenterOf(hit == null ? new BlockPos(to) : hit.getBlockPos()).add(0.0D, -1.0D, 0.0D);
        BlockPos place = new BlockPos(above);
        if (!C.isPassable(level, place)) {
            return;
        }
        OminousItemSpawner item = OminousItemSpawner.create(level, this.ominousItems.get(level.rand.nextInt(this.ominousItems.size())).copy());
        item.setPosition(above.x, above.y, above.z);
        level.spawnEntity(item);
        level.playSound(null, place, ModSounds.TRIAL_SPAWNER_SPAWN_ITEM_BEGIN.get(), SoundCategory.BLOCKS, 1.0F,
                (level.rand.nextFloat() - level.rand.nextFloat()) * 0.2F + 1.0F);
        this.cooldownEndsAt = level.getTotalWorldTime() + TICKS_BETWEEN_OMINOUS_ITEMS;
    }

    // --- client -------------------------------------------------------------------------------------------------

    public static void clientTick(World level, BlockPos pos, IBlockState state, TrialSpawnerBlockEntity spawner) {
        Random random = level.rand;
        TrialSpawnerState now = state.getValue(TrialSpawnerBlock.STATE);
        boolean ominous = state.getValue(TrialSpawnerBlock.OMINOUS);
        switch (now) {
            case WAITING_FOR_PLAYERS, WAITING_FOR_REWARD_EJECTION, EJECTING_REWARD -> {
                if (random.nextInt(2) == 0) {
                    particle(level, near(pos, random, 0.9F), ominous ? ParticleTypes.SOUL_FIRE_FLAME : ModParticles.SMALL_FLAME);
                }
            }
            case ACTIVE -> {
                Vec3d at = near(pos, random, 1.0F);
                particle(level, at, ParticleTypes.SMOKE);
                particle(level, at, ominous ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.FLAME);
            }
            case COOLDOWN -> {
                if (random.nextInt(3) == 0) {
                    particle(level, near(pos, random, 0.9F), ParticleTypes.SMOKE);
                }
                if (level.getTotalWorldTime() % 20L == 0L) {
                    for (int i = random.nextInt(4) + 20; i > 0; i--) {
                        particle(level, C.atCenterOf(pos).add(0.0D, 0.5D, 0.0D), ParticleTypes.SMOKE);
                    }
                }
            }
            default -> {
            }
        }
        if (now.showsMob()) {
            spawner.lastSpin = spawner.spin;
            spawner.spin = (spawner.spin + now.spinSpeed() / (Math.max(0L, spawner.nextMobAt - level.getTotalWorldTime()) + 200.0D)) % 360.0D;
            if (random.nextFloat() <= 0.02F) {
                Later.playLocalSound(level, pos, ominous ? ModSounds.TRIAL_SPAWNER_AMBIENT_OMINOUS.get() : ModSounds.TRIAL_SPAWNER_AMBIENT.get(), SoundCategory.BLOCKS,
                        random.nextFloat() * 0.25F + 0.75F, random.nextFloat() + 0.5F, false);
            }
        }
    }

    private static Vec3d near(BlockPos pos, Random random, float width) {
        return C.atCenterOf(pos).add((random.nextFloat() - 0.5F) * width, (random.nextFloat() - 0.5F) * width, (random.nextFloat() - 0.5F) * width);
    }

    private static void particle(World level, Vec3d at, ParticleType particle) {
        C.addParticle(level, particle, at.x, at.y, at.z, 0.0D, 0.0D, 0.0D);
    }

    /** The mob that turns inside, or null when the spawner shows none. */
    @Nullable
    public Entity getShownMob() {
        if (this.world == null || !this.getState().showsMob()) {
            return null;
        }
        if (this.shownMob == null && this.nextMob != null && this.nextMob.getCompoundTag("entity").hasKey("id", Constants.NBT.TAG_STRING)) {
            this.shownMob = EntityList.createEntityFromNBT(this.nextMob.getCompoundTag("entity"), this.world);
        }
        return this.shownMob;
    }

    public double getSpin(float partialTick) {
        return this.lastSpin + (this.spin - this.lastSpin) * partialTick;
    }

    // --- data ---------------------------------------------------------------------------------------------------

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        if (tag.hasKey("normal_config", Constants.NBT.TAG_COMPOUND) || tag.hasKey("ominous_config", Constants.NBT.TAG_COMPOUND) || tag.hasKey("mob_kind", Constants.NBT.TAG_STRING)) {
            this.normalTag = tag.hasKey("mob_kind", Constants.NBT.TAG_STRING) ? oldConfig(tag.getString("mob_kind")) : tag.getCompoundTag("normal_config").copy();
            this.ominousTag = tag.getCompoundTag("ominous_config").copy();
            this.normalConfig = new TrialSpawnerConfig(this.normalTag);
            NBTTagCompound both = this.normalTag.copy();
            both.merge(this.ominousTag);
            this.ominousConfig = new TrialSpawnerConfig(both);
        }
        this.cooldownLength = tag.hasKey("target_cooldown_length", Constants.NBT.TAG_ANY_NUMERIC) ? tag.getInteger("target_cooldown_length") : 36000;
        this.playerRange = tag.hasKey("required_player_range", Constants.NBT.TAG_ANY_NUMERIC) ? tag.getInteger("required_player_range") : 14;
        this.players.clear();
        this.mobs.clear();
        readIds(tag, "registered_players", this.players);
        readIds(tag, "current_mobs", this.mobs);
        this.cooldownEndsAt = tag.getLong("cooldown_ends_at");
        this.nextMobAt = tag.getLong("next_mob_spawns_at");
        this.spawned = tag.getInteger("total_mobs_spawned");
        NBTTagCompound before = this.nextMob;
        this.nextMob = tag.hasKey("spawn_data", Constants.NBT.TAG_COMPOUND) ? tag.getCompoundTag("spawn_data") : null;
        if (before != null && !before.equals(this.nextMob)) {
            this.shownMob = null;
        }
        this.rewardTable = tag.hasKey("ejecting_loot_table", Constants.NBT.TAG_STRING) ? new ResourceLocation(tag.getString("ejecting_loot_table")) : null;
    }

    /** The first versions of the mod wrote only the kind of the mob. */
    private static NBTTagCompound oldConfig(String kind) {
        NBTTagCompound entity = new NBTTagCompound();
        entity.setString("id", (kind.equals("breeze") || kind.equals("bogged") ? "onetwentyone:" : "minecraft:") + kind);
        NBTTagCompound data = new NBTTagCompound();
        data.setTag("entity", entity);
        NBTTagCompound entry = new NBTTagCompound();
        entry.setTag("data", data);
        entry.setInteger("weight", 1);
        NBTTagList potentials = new NBTTagList();
        potentials.appendTag(entry);
        NBTTagCompound config = new NBTTagCompound();
        config.setTag("spawn_potentials", potentials);
        return config;
    }

    private static void readIds(NBTTagCompound tag, String key, Set<UUID> ids) {
        for (NBTBase id : tag.getTagList(key, Constants.NBT.TAG_COMPOUND)) {
            ids.add(NBTUtil.getUUIDFromTag((NBTTagCompound) id));
        }
    }

    private static void writeIds(NBTTagCompound tag, String key, Set<UUID> ids) {
        NBTTagList list = new NBTTagList();
        for (UUID id : ids) {
            list.appendTag(NBTUtil.createUUIDTag(id));
        }
        tag.setTag(key, list);
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        tag.setTag("normal_config", this.normalTag.copy());
        tag.setTag("ominous_config", this.ominousTag.copy());
        tag.setInteger("target_cooldown_length", this.cooldownLength);
        tag.setInteger("required_player_range", this.playerRange);
        writeIds(tag, "registered_players", this.players);
        writeIds(tag, "current_mobs", this.mobs);
        tag.setLong("cooldown_ends_at", this.cooldownEndsAt);
        tag.setLong("next_mob_spawns_at", this.nextMobAt);
        tag.setInteger("total_mobs_spawned", this.spawned);
        if (this.nextMob != null) {
            tag.setTag("spawn_data", this.nextMob.copy());
        }
        if (this.rewardTable != null) {
            tag.setString("ejecting_loot_table", this.rewardTable.toString());
        }
        return tag;
    }

    @Override
    public NBTTagCompound getUpdateTag() {
        NBTTagCompound tag = new NBTTagCompound();
        tag.setLong("next_mob_spawns_at", this.nextMobAt);
        if (this.nextMob != null) {
            tag.setTag("spawn_data", this.nextMob.copy());
        }
        return tag;
    }

    @Override
    public boolean onlyOpsCanSetNbt() {
        return true;
    }
}
