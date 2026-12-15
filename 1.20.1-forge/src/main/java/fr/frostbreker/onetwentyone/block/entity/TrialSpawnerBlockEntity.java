package fr.frostbreker.onetwentyone.block.entity;

import fr.frostbreker.onetwentyone.block.TrialSpawnerBlock;
import fr.frostbreker.onetwentyone.block.TrialSpawnerBlock.TrialState;
import fr.frostbreker.onetwentyone.init.ModBlockEntities;
import fr.frostbreker.onetwentyone.init.ModEffects;
import fr.frostbreker.onetwentyone.init.ModEntities;
import fr.frostbreker.onetwentyone.init.ModItems;
import fr.frostbreker.onetwentyone.init.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * BlockEntity for the 1.21 Trial Spawner: wave combat loop, Ominous conversion, reward ejection, 30-min cooldown.
 */
public class TrialSpawnerBlockEntity extends BlockEntity {
    private static final int DETECTION_RADIUS = 14;
    private static final int COOLDOWN_TICKS = 36000; // 30 minutes

    private final Set<UUID> activeMobs = new HashSet<>();
    private final Set<UUID> detectedPlayers = new HashSet<>();
    private String mobKind = "breeze"; // "breeze", "bogged", "skeleton", "zombie"
    private int totalMobsToSpawn = 4;
    private int spawnedCount = 0;
    private int spawnDelay = 40;
    private int cooldownTicks = 0;

    public TrialSpawnerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.TRIAL_SPAWNER.get(), pos, state);
    }

    public void setMobKind(String mobKind) {
        this.mobKind = mobKind;
        setChanged();
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, TrialSpawnerBlockEntity be) {
        if (!(level instanceof ServerLevel serverLevel) || level.getGameTime() % 10 != 0) {
            return;
        }

        TrialState currentState = state.getValue(TrialSpawnerBlock.TRIAL_STATE);
        boolean ominous = state.getValue(TrialSpawnerBlock.OMINOUS);

        if (currentState == TrialState.COOLDOWN) {
            be.cooldownTicks -= 10;
            if (be.cooldownTicks <= 0) {
                be.resetSpawner();
                serverLevel.setBlock(pos, state.setValue(TrialSpawnerBlock.TRIAL_STATE, TrialState.INACTIVE)
                        .setValue(TrialSpawnerBlock.OMINOUS, false), 3);
            }
            return;
        }

        AABB searchBox = new AABB(pos).inflate(DETECTION_RADIUS);
        List<Player> players = serverLevel.getEntitiesOfClass(Player.class, searchBox,
                p -> !p.isCreative() && !p.isSpectator() && p.isAlive());

        if (players.isEmpty()) {
            if (currentState == TrialState.ACTIVE && be.activeMobs.isEmpty()) {
                serverLevel.setBlock(pos, state.setValue(TrialSpawnerBlock.TRIAL_STATE, TrialState.INACTIVE), 3);
            }
            return;
        }

        // Track participating players & check for Bad Omen / Trial Omen
        for (Player player : players) {
            be.detectedPlayers.add(player.getUUID());
            if (!ominous) {
                if (player.hasEffect(ModEffects.TRIAL_OMEN.get())) {
                    ominous = true;
                } else if (player.hasEffect(MobEffects.BAD_OMEN)) {
                    MobEffectInstance badOmen = player.getEffect(MobEffects.BAD_OMEN);
                    int amp = badOmen != null ? badOmen.getAmplifier() : 0;
                    player.removeEffect(MobEffects.BAD_OMEN);
                    player.addEffect(new MobEffectInstance(ModEffects.TRIAL_OMEN.get(), 18000 * (amp + 1), 0));
                    ominous = true;
                }
            }
        }

        if (currentState == TrialState.INACTIVE) {
            be.totalMobsToSpawn = (ominous ? 5 : 4) + Math.max(0, be.detectedPlayers.size() - 1) * 2;
            be.spawnedCount = 0;
            be.spawnDelay = 20;
            serverLevel.setBlock(pos, state.setValue(TrialSpawnerBlock.TRIAL_STATE, TrialState.ACTIVE)
                    .setValue(TrialSpawnerBlock.OMINOUS, ominous), 3);
            serverLevel.playSound(null, pos, ominous ? ModSounds.TRIAL_SPAWNER_OMINOUS_ACTIVATE.get() : SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 1.0F, 1.0F);
            be.setChanged();
            return;
        }

        if (currentState == TrialState.ACTIVE) {
            // Update ominous flag if upgraded mid-fight
            if (ominous && !state.getValue(TrialSpawnerBlock.OMINOUS)) {
                serverLevel.setBlock(pos, state.setValue(TrialSpawnerBlock.OMINOUS, true), 3);
            }

            // Prune dead mobs
            be.activeMobs.removeIf(uuid -> {
                Entity e = serverLevel.getEntity(uuid);
                return e == null || !e.isAlive();
            });

            // Spawn more mobs if needed
            if (be.spawnedCount < be.totalMobsToSpawn && be.activeMobs.size() < 3) {
                be.spawnDelay -= 10;
                if (be.spawnDelay <= 0) {
                    be.spawnTrialMob(serverLevel, pos, ominous);
                    be.spawnedCount++;
                    be.spawnDelay = 40;
                    be.setChanged();
                }
            }

            // Ominous Trial Spawner overhead projectiles (vanilla 1.21: every ~8s above a player)
            if (ominous && !players.isEmpty() && serverLevel.getGameTime() % 160 == 0) {
                Player target = players.get(serverLevel.random.nextInt(players.size()));
                be.spawnOminousProjectile(serverLevel, target);
            }

            // Check completion
            if (be.spawnedCount >= be.totalMobsToSpawn && be.activeMobs.isEmpty()) {
                be.ejectRewards(serverLevel, pos, ominous);
                be.cooldownTicks = COOLDOWN_TICKS;
                serverLevel.setBlock(pos, state.setValue(TrialSpawnerBlock.TRIAL_STATE, TrialState.COOLDOWN)
                        .setValue(TrialSpawnerBlock.OMINOUS, false), 3);
                be.setChanged();
            }
        }
    }

    private void spawnTrialMob(ServerLevel level, BlockPos pos, boolean ominous) {
        EntityType<? extends Mob> type = switch (this.mobKind) {
            case "breeze" -> ModEntities.BREEZE.get();
            case "bogged" -> ModEntities.BOGGED.get();
            case "zombie" -> EntityType.ZOMBIE;
            case "husk" -> EntityType.HUSK;
            case "stray" -> EntityType.STRAY;
            case "spider" -> EntityType.SPIDER;
            case "cave_spider" -> EntityType.CAVE_SPIDER;
            case "slime" -> EntityType.SLIME;
            case "silverfish" -> EntityType.SILVERFISH;
            default -> EntityType.SKELETON;
        };

        Mob mob = type.create(level);
        if (mob == null) {
            return;
        }

        double x = pos.getX() + 0.5 + (level.random.nextDouble() - 0.5) * 4.0;
        double y = pos.getY() + 1.0;
        double z = pos.getZ() + 0.5 + (level.random.nextDouble() - 0.5) * 4.0;
        mob.moveTo(x, y, z, level.random.nextFloat() * 360.0F, 0.0F);
        mob.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.SPAWNER, null, null);
        mob.setPersistenceRequired();

        if (ominous && type != ModEntities.BREEZE.get()) {
            mob.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET));
            mob.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE));
        }

        level.addFreshEntity(mob);
        this.activeMobs.add(mob.getUUID());
        level.sendParticles(ominous ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.FLAME,
                x, y + 0.5, z, 12, 0.3, 0.4, 0.3, 0.05);
        level.playSound(null, pos, ModSounds.TRIAL_SPAWNER_SPAWN.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
    }

    private void spawnOminousProjectile(ServerLevel level, Player target) {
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
            net.minecraft.world.item.alchemy.Potion pot = switch (pick) {
                case 1 -> ModEffects.WIND_CHARGED_POTION.get();
                case 2 -> ModEffects.WEAVING_POTION.get();
                case 3 -> ModEffects.OOZING_POTION.get();
                case 4 -> ModEffects.INFESTED_POTION.get();
                default -> net.minecraft.world.item.alchemy.Potions.SLOWNESS;
            };
            net.minecraft.world.entity.projectile.ThrownPotion tp = new net.minecraft.world.entity.projectile.ThrownPotion(EntityType.POTION, level);
            tp.setPos(px, py, pz);
            tp.setItem(net.minecraft.world.item.alchemy.PotionUtils.setPotion(new ItemStack(Items.LINGERING_POTION), pot));
            tp.setDeltaMovement(0.0, -0.35, 0.0);
            level.addFreshEntity(tp);
        }
        level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, px, py, pz, 8, 0.25, 0.25, 0.25, 0.02);
    }

    private void ejectRewards(ServerLevel level, BlockPos pos, boolean ominous) {
        int players = Math.max(1, this.detectedPlayers.size());
        for (int i = 0; i < players; i++) {
            ItemStack key = new ItemStack(ominous ? ModItems.OMINOUS_TRIAL_KEY.get() : ModItems.TRIAL_KEY.get());
            ejectItem(level, pos, key);
            if (level.random.nextFloat() < 0.5F) {
                ejectItem(level, pos, new ItemStack(Items.EMERALD, 1 + level.random.nextInt(3)));
            }
            if (ominous && level.random.nextFloat() < 0.35F) {
                ejectItem(level, pos, new ItemStack(ModItems.OMINOUS_BOTTLE.get()));
            }
        }
        level.playSound(null, pos, ModSounds.TRIAL_SPAWNER_EJECT.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER, pos.getX() + 0.5, pos.getY() + 1.2, pos.getZ() + 0.5, 16, 0.4, 0.4, 0.4, 0.1);
    }

    private void ejectItem(ServerLevel level, BlockPos pos, ItemStack stack) {
        ItemEntity item = new ItemEntity(level, pos.getX() + 0.5, pos.getY() + 1.1, pos.getZ() + 0.5, stack);
        item.setDeltaMovement((level.random.nextDouble() - 0.5) * 0.2, 0.35, (level.random.nextDouble() - 0.5) * 0.2);
        level.addFreshEntity(item);
    }

    private void resetSpawner() {
        this.activeMobs.clear();
        this.detectedPlayers.clear();
        this.spawnedCount = 0;
        this.cooldownTicks = 0;
        setChanged();
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putString("mob_kind", this.mobKind);
        tag.putInt("total_mobs", this.totalMobsToSpawn);
        tag.putInt("spawned_count", this.spawnedCount);
        tag.putInt("cooldown_ticks", this.cooldownTicks);
        ListTag mobList = new ListTag();
        for (UUID id : this.activeMobs) {
            mobList.add(StringTag.valueOf(id.toString()));
        }
        tag.put("active_mobs", mobList);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        if (tag.contains("mob_kind")) {
            this.mobKind = tag.getString("mob_kind");
        }
        this.totalMobsToSpawn = tag.getInt("total_mobs");
        this.spawnedCount = tag.getInt("spawned_count");
        this.cooldownTicks = tag.getInt("cooldown_ticks");
        this.activeMobs.clear();
        ListTag mobList = tag.getList("active_mobs", Tag.TAG_STRING);
        for (int i = 0; i < mobList.size(); i++) {
            try {
                this.activeMobs.add(UUID.fromString(mobList.getString(i)));
            } catch (IllegalArgumentException ignored) {
            }
        }
    }
}
