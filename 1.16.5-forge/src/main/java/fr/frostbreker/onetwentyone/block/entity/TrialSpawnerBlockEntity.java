package fr.frostbreker.onetwentyone.block.entity;

import fr.frostbreker.onetwentyone.block.TrialSpawnerBlock;
import fr.frostbreker.onetwentyone.block.TrialSpawnerBlock.TrialState;
import fr.frostbreker.onetwentyone.init.ModBlockEntities;
import fr.frostbreker.onetwentyone.init.ModEffects;
import fr.frostbreker.onetwentyone.init.ModEntities;
import fr.frostbreker.onetwentyone.init.ModItems;
import fr.frostbreker.onetwentyone.init.ModSounds;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.item.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.nbt.ListNBT;
import net.minecraft.nbt.StringNBT;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.tileentity.ITickableTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.common.util.Constants;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public class TrialSpawnerBlockEntity extends TileEntity implements ITickableTileEntity {
    private static final int DETECTION_RADIUS = 14;
    private static final int COOLDOWN_TICKS = 36000;

    private final Set<UUID> activeMobs = new HashSet<>();
    private final Set<UUID> detectedPlayers = new HashSet<>();
    private String mobKind = "breeze";
    private int totalMobsToSpawn = 4;
    private int spawnedCount = 0;
    private int spawnDelay = 40;
    private int cooldownTicks = 0;

    public TrialSpawnerBlockEntity() {
        super(ModBlockEntities.TRIAL_SPAWNER.get());
    }

    public void setMobKind(String mobKind) {
        this.mobKind = mobKind;
        setChanged();
    }

    @Override
    public void tick() {
        if (!(this.level instanceof ServerWorld) || this.level.getGameTime() % 10 != 0) {
            return;
        }
        ServerWorld serverLevel = (ServerWorld) this.level;
        BlockPos pos = this.worldPosition;
        BlockState state = this.getBlockState();
        if (!(state.getBlock() instanceof TrialSpawnerBlock)) {
            return;
        }

        TrialState currentState = state.getValue(TrialSpawnerBlock.TRIAL_STATE);
        boolean ominous = state.getValue(TrialSpawnerBlock.OMINOUS);

        if (currentState == TrialState.COOLDOWN) {
            cooldownTicks -= 10;
            if (cooldownTicks <= 0) {
                resetSpawner();
                serverLevel.setBlock(pos, state.setValue(TrialSpawnerBlock.TRIAL_STATE, TrialState.INACTIVE)
                        .setValue(TrialSpawnerBlock.OMINOUS, false), 3);
            }
            return;
        }

        AxisAlignedBB searchBox = new AxisAlignedBB(pos).inflate(DETECTION_RADIUS);
        List<PlayerEntity> players = serverLevel.getEntitiesOfClass(PlayerEntity.class, searchBox,
                p -> !p.isCreative() && !p.isSpectator() && p.isAlive());

        if (players.isEmpty()) {
            if (currentState == TrialState.ACTIVE && activeMobs.isEmpty()) {
                serverLevel.setBlock(pos, state.setValue(TrialSpawnerBlock.TRIAL_STATE, TrialState.INACTIVE), 3);
            }
            return;
        }

        for (PlayerEntity player : players) {
            detectedPlayers.add(player.getUUID());
            if (!ominous) {
                if (player.hasEffect(ModEffects.TRIAL_OMEN.get())) {
                    ominous = true;
                } else if (player.hasEffect(Effects.BAD_OMEN)) {
                    EffectInstance badOmen = player.getEffect(Effects.BAD_OMEN);
                    int amp = badOmen != null ? badOmen.getAmplifier() : 0;
                    player.removeEffect(Effects.BAD_OMEN);
                    player.addEffect(new EffectInstance(ModEffects.TRIAL_OMEN.get(), 18000 * (amp + 1), 0));
                    ominous = true;
                }
            }
        }

        if (currentState == TrialState.INACTIVE) {
            totalMobsToSpawn = (ominous ? 5 : 4) + Math.max(0, detectedPlayers.size() - 1) * 2;
            spawnedCount = 0;
            spawnDelay = 20;
            serverLevel.setBlock(pos, state.setValue(TrialSpawnerBlock.TRIAL_STATE, TrialState.ACTIVE)
                    .setValue(TrialSpawnerBlock.OMINOUS, ominous), 3);
            serverLevel.playSound(null, pos, ominous ? ModSounds.TRIAL_SPAWNER_OMINOUS_ACTIVATE.get() : SoundEvents.BEACON_ACTIVATE, SoundCategory.BLOCKS, 1.0F, 1.0F);
            setChanged();
            return;
        }

        if (currentState == TrialState.ACTIVE) {
            if (ominous && !state.getValue(TrialSpawnerBlock.OMINOUS)) {
                serverLevel.setBlock(pos, state.setValue(TrialSpawnerBlock.OMINOUS, true), 3);
            }

            activeMobs.removeIf(uuid -> {
                Entity e = serverLevel.getEntity(uuid);
                return e == null || !e.isAlive();
            });

            if (spawnedCount < totalMobsToSpawn && activeMobs.size() < 3) {
                spawnDelay -= 10;
                if (spawnDelay <= 0) {
                    spawnTrialMob(serverLevel, pos, ominous);
                    spawnedCount++;
                    spawnDelay = 40;
                    setChanged();
                }
            }

            if (ominous && !players.isEmpty() && serverLevel.getGameTime() % 160 == 0) {
                PlayerEntity target = players.get(serverLevel.random.nextInt(players.size()));
                spawnOminousProjectile(serverLevel, target);
            }

            if (spawnedCount >= totalMobsToSpawn && activeMobs.isEmpty()) {
                ejectRewards(serverLevel, pos, ominous);
                cooldownTicks = COOLDOWN_TICKS;
                serverLevel.setBlock(pos, state.setValue(TrialSpawnerBlock.TRIAL_STATE, TrialState.COOLDOWN)
                        .setValue(TrialSpawnerBlock.OMINOUS, false), 3);
                setChanged();
            }
        }
    }

    private void spawnTrialMob(ServerWorld level, BlockPos pos, boolean ominous) {
        EntityType<? extends MobEntity> type;
        if ("breeze".equals(mobKind)) type = ModEntities.BREEZE.get();
        else if ("bogged".equals(mobKind)) type = ModEntities.BOGGED.get();
        else if ("zombie".equals(mobKind)) type = EntityType.ZOMBIE;
        else if ("husk".equals(mobKind)) type = EntityType.HUSK;
        else if ("stray".equals(mobKind)) type = EntityType.STRAY;
        else if ("spider".equals(mobKind)) type = EntityType.SPIDER;
        else if ("cave_spider".equals(mobKind)) type = EntityType.CAVE_SPIDER;
        else if ("slime".equals(mobKind)) type = EntityType.SLIME;
        else if ("silverfish".equals(mobKind)) type = EntityType.SILVERFISH;
        else type = EntityType.SKELETON;

        MobEntity mob = type.create(level);
        if (mob == null) return;

        double x = pos.getX() + 0.5 + (level.random.nextDouble() - 0.5) * 4.0;
        double y = pos.getY() + 1.0;
        double z = pos.getZ() + 0.5 + (level.random.nextDouble() - 0.5) * 4.0;
        mob.moveTo(x, y, z, level.random.nextFloat() * 360.0F, 0.0F);
        mob.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), SpawnReason.SPAWNER, null, null);
        mob.setPersistenceRequired();

        if (ominous && type != ModEntities.BREEZE.get()) {
            mob.setItemSlot(EquipmentSlotType.HEAD, new ItemStack(Items.IRON_HELMET));
            mob.setItemSlot(EquipmentSlotType.CHEST, new ItemStack(Items.IRON_CHESTPLATE));
        }

        level.addFreshEntity(mob);
        activeMobs.add(mob.getUUID());
        level.sendParticles(ominous ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.FLAME, x, y + 0.5, z, 12, 0.3, 0.4, 0.3, 0.05);
        level.playSound(null, pos, ModSounds.TRIAL_SPAWNER_SPAWN.get(), SoundCategory.BLOCKS, 1.0F, 1.0F);
    }

    private void spawnOminousProjectile(ServerWorld level, PlayerEntity target) {
        double px = target.getX() + (level.random.nextDouble() - 0.5) * 2.0;
        double py = target.getY() + 3.2;
        double pz = target.getZ() + (level.random.nextDouble() - 0.5) * 2.0;
        int pick = level.random.nextInt(6);
        if (pick == 0) {
            fr.frostbreker.onetwentyone.entity.WindChargeProjectile wc = new fr.frostbreker.onetwentyone.entity.WindChargeProjectile(ModEntities.WIND_CHARGE.get(), level);
            wc.setPos(px, py, pz);
            wc.setDeltaMovement(0.0, -0.5, 0.0);
            level.addFreshEntity(wc);
        } else {
            net.minecraft.potion.Potion pot;
            if (pick == 1) pot = ModEffects.WIND_CHARGED_POTION.get();
            else if (pick == 2) pot = ModEffects.WEAVING_POTION.get();
            else if (pick == 3) pot = ModEffects.OOZING_POTION.get();
            else if (pick == 4) pot = ModEffects.INFESTED_POTION.get();
            else pot = net.minecraft.potion.Potions.SLOWNESS;
            net.minecraft.entity.projectile.PotionEntity tp = new net.minecraft.entity.projectile.PotionEntity(EntityType.POTION, level);
            tp.setPos(px, py, pz);
            tp.setItem(net.minecraft.potion.PotionUtils.setPotion(new ItemStack(Items.LINGERING_POTION), pot));
            tp.setDeltaMovement(0.0, -0.35, 0.0);
            level.addFreshEntity(tp);
        }
        level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, px, py, pz, 8, 0.25, 0.25, 0.25, 0.02);
    }

    private void ejectRewards(ServerWorld level, BlockPos pos, boolean ominous) {
        int players = Math.max(1, detectedPlayers.size());
        for (int i = 0; i < players; i++) {
            ejectItem(level, pos, new ItemStack(ominous ? ModItems.OMINOUS_TRIAL_KEY.get() : ModItems.TRIAL_KEY.get()));
            if (level.random.nextFloat() < 0.5F) {
                ejectItem(level, pos, new ItemStack(Items.EMERALD, 1 + level.random.nextInt(3)));
            }
            if (ominous && level.random.nextFloat() < 0.35F) {
                ejectItem(level, pos, new ItemStack(ModItems.OMINOUS_BOTTLE.get()));
            }
        }
        level.playSound(null, pos, ModSounds.TRIAL_SPAWNER_EJECT.get(), SoundCategory.BLOCKS, 1.0F, 1.0F);
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER, pos.getX() + 0.5, pos.getY() + 1.2, pos.getZ() + 0.5, 16, 0.4, 0.4, 0.4, 0.1);
    }

    private void ejectItem(ServerWorld level, BlockPos pos, ItemStack stack) {
        ItemEntity item = new ItemEntity(level, pos.getX() + 0.5, pos.getY() + 1.1, pos.getZ() + 0.5, stack);
        item.setDeltaMovement((level.random.nextDouble() - 0.5) * 0.2, 0.35, (level.random.nextDouble() - 0.5) * 0.2);
        level.addFreshEntity(item);
    }

    private void resetSpawner() {
        activeMobs.clear();
        detectedPlayers.clear();
        spawnedCount = 0;
        cooldownTicks = 0;
        setChanged();
    }

    @Override
    public CompoundNBT save(CompoundNBT tag) {
        super.save(tag);
        tag.putString("mob_kind", mobKind);
        tag.putInt("total_mobs", totalMobsToSpawn);
        tag.putInt("spawned_count", spawnedCount);
        tag.putInt("cooldown_ticks", cooldownTicks);
        ListNBT mobList = new ListNBT();
        for (UUID id : activeMobs) mobList.add(StringNBT.valueOf(id.toString()));
        tag.put("active_mobs", mobList);
        return tag;
    }

    @Override
    public void load(BlockState state, CompoundNBT tag) {
        super.load(state, tag);
        if (tag.contains("mob_kind")) mobKind = tag.getString("mob_kind");
        totalMobsToSpawn = tag.getInt("total_mobs");
        spawnedCount = tag.getInt("spawned_count");
        cooldownTicks = tag.getInt("cooldown_ticks");
        activeMobs.clear();
        ListNBT mobList = tag.getList("active_mobs", Constants.NBT.TAG_STRING);
        for (int i = 0; i < mobList.size(); i++) {
            try { activeMobs.add(UUID.fromString(mobList.getString(i))); } catch (IllegalArgumentException ignored) {}
        }
    }
}
