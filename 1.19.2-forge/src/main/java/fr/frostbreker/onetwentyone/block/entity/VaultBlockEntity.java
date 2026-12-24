package fr.frostbreker.onetwentyone.block.entity;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.block.VaultBlock;
import fr.frostbreker.onetwentyone.block.VaultState;
import fr.frostbreker.onetwentyone.init.ModBlockEntities;
import fr.frostbreker.onetwentyone.init.ModItems;
import fr.frostbreker.onetwentyone.init.ModParticles;
import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.trial.ChamberLoot;
import fr.frostbreker.onetwentyone.trial.TrialEvents;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public class VaultBlockEntity extends BlockEntity {
    private static final ResourceLocation REWARD = OneTwentyOneMod.id("chests/trial_chambers/reward");
    private static final ResourceLocation OMINOUS_REWARD = OneTwentyOneMod.id("chests/trial_chambers/reward_ominous");
    private static final int REMEMBERED_PLAYERS = 128;
    private static final int UNLOCKING_TICKS = 14;

    // The rules of this vault. Without a table and a key of its own it follows its block state.
    @Nullable
    private ResourceLocation lootTable;
    @Nullable
    private ResourceLocation shownTable;
    private ItemStack key = ItemStack.EMPTY;
    private double activationRange = 4.0D;
    private double deactivationRange = 4.5D;

    private final Set<UUID> rewarded = new LinkedHashSet<>();
    private final List<ItemStack> toEject = new ArrayList<>();
    private long resumesAt;
    private int ejections;
    private long lastFail;

    private ItemStack shown = ItemStack.EMPTY;
    private final Set<UUID> connected = new LinkedHashSet<>();
    private boolean dirty;

    private float spin;
    private float lastSpin;

    public VaultBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.VAULT.get(), pos, state);
    }

    private boolean isOminous() {
        return this.getBlockState().getValue(VaultBlock.OMINOUS);
    }

    private ResourceLocation lootTable() {
        return this.lootTable != null ? this.lootTable : this.isOminous() ? OMINOUS_REWARD : REWARD;
    }

    private ItemStack key() {
        return !this.key.isEmpty() ? this.key : new ItemStack(this.isOminous() ? ModItems.OMINOUS_TRIAL_KEY.get() : ModItems.TRIAL_KEY.get());
    }

    public ItemStack getDisplayItem() {
        return this.shown;
    }

    // --- server -------------------------------------------------------------------------------------------------

    public static void serverTick(Level level, BlockPos pos, BlockState state, VaultBlockEntity vault) {
        vault.tick((ServerLevel) level, pos, state);
    }

    private void tick(ServerLevel level, BlockPos pos, BlockState state) {
        VaultState now = state.getValue(VaultBlock.STATE);
        if (level.getGameTime() % 20L == 0L && now == VaultState.ACTIVE) {
            this.showRandomItem(level, pos);
        }
        if (level.getGameTime() >= this.resumesAt) {
            VaultState next = this.nextState(level, pos, now);
            if (next != now) {
                this.changeState(level, pos, state, next);
            }
        }
        if (this.dirty) {
            this.dirty = false;
            this.setChanged();
            level.sendBlockUpdated(pos, state, this.getBlockState(), 2);
        }
    }

    private VaultState nextState(ServerLevel level, BlockPos pos, VaultState state) {
        this.resumesAt = level.getGameTime() + 20L;
        switch (state) {
            case INACTIVE:
                return this.connect(level, pos, this.activationRange);
            case ACTIVE:
                return this.connect(level, pos, this.deactivationRange);
            case UNLOCKING:
                return VaultState.EJECTING;
            default:
                if (this.toEject.isEmpty()) {
                    this.ejections = 0;
                    return this.connect(level, pos, this.deactivationRange);
                }
                float progress = this.ejections == 1 ? 1.0F : 1.0F - Mth.inverseLerp(this.toEject.size(), 1.0F, this.ejections);
                DefaultDispenseItemBehavior.spawnItem(level, this.toEject.remove(this.toEject.size() - 1), 2, Direction.UP, Vec3.atBottomCenterOf(pos).add(0.0D, 1.2D, 0.0D));
                TrialEvents.send(level, TrialEvents.VAULT_EJECT_ITEM, pos, 0);
                level.playSound(null, pos, ModSounds.VAULT_EJECT_ITEM.get(), SoundSource.BLOCKS, 1.0F, 0.8F + 0.4F * progress);
                this.show(this.toEject.isEmpty() ? ItemStack.EMPTY : this.toEject.get(this.toEject.size() - 1));
                this.setChanged();
                return state;
        }
    }

    /** The vault wakes only for players who have not had its treasure. */
    private VaultState connect(ServerLevel level, BlockPos pos, double range) {
        Set<UUID> near = new LinkedHashSet<>();
        for (Player player : level.getPlayers(player -> !player.isSpectator() && player.blockPosition().closerThan(pos, range))) {
            if (!this.rewarded.contains(player.getUUID())) {
                near.add(player.getUUID());
            }
        }
        if (!this.connected.equals(near)) {
            this.connected.clear();
            this.connected.addAll(near);
            this.dirty = true;
        }
        return near.isEmpty() ? VaultState.INACTIVE : VaultState.ACTIVE;
    }

    private void changeState(ServerLevel level, BlockPos pos, BlockState state, VaultState next) {
        VaultState before = state.getValue(VaultBlock.STATE);
        int ominous = this.isOminous() ? 1 : 0;
        level.setBlock(pos, state.setValue(VaultBlock.STATE, next), 3);
        if (before == VaultState.EJECTING) {
            level.playSound(null, pos, ModSounds.VAULT_CLOSE_SHUTTER.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
        }
        switch (next) {
            case INACTIVE -> {
                this.show(ItemStack.EMPTY);
                TrialEvents.send(level, TrialEvents.VAULT_DEACTIVATE, pos, ominous);
            }
            case ACTIVE -> {
                if (this.shown.isEmpty()) {
                    this.showRandomItem(level, pos);
                }
                TrialEvents.send(level, TrialEvents.VAULT_ACTIVATE, pos, ominous);
            }
            case UNLOCKING -> level.playSound(null, pos, ModSounds.VAULT_INSERT_ITEM.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
            case EJECTING -> level.playSound(null, pos, ModSounds.VAULT_OPEN_SHUTTER.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
        }
        this.setChanged();
    }

    private void show(ItemStack stack) {
        if (!ItemStack.matches(this.shown, stack)) {
            this.shown = stack.copy();
            this.dirty = true;
        }
    }

    private void showRandomItem(ServerLevel level, BlockPos pos) {
        List<ItemStack> items = ChamberLoot.rollVault(level, this.shownTable != null ? this.shownTable : this.lootTable(), pos, null);
        this.show(items.isEmpty() ? ItemStack.EMPTY : items.get(level.random.nextInt(items.size())));
    }

    public void tryInsertKey(ServerLevel level, BlockState state, Player player, ItemStack stack) {
        BlockPos pos = this.worldPosition;
        ItemStack wanted = this.key();
        if (!ItemStack.isSameItemSameTags(stack, wanted) || stack.getCount() < wanted.getCount()) {
            this.refuse(level, pos, ModSounds.VAULT_INSERT_ITEM_FAIL.get());
            return;
        }
        if (this.rewarded.contains(player.getUUID())) {
            this.refuse(level, pos, ModSounds.VAULT_REJECT_REWARDED_PLAYER.get());
            return;
        }
        List<ItemStack> items = ChamberLoot.rollVault(level, this.lootTable(), pos, player);
        if (items.isEmpty()) {
            return;
        }
        player.awardStat(Stats.ITEM_USED.get(stack.getItem()));
        if (!player.getAbilities().instabuild) {
            stack.shrink(wanted.getCount());
        }
        this.toEject.clear();
        this.toEject.addAll(items);
        this.ejections = items.size();
        this.show(items.get(items.size() - 1));
        this.resumesAt = level.getGameTime() + UNLOCKING_TICKS;
        this.changeState(level, pos, state, VaultState.UNLOCKING);
        this.rewarded.add(player.getUUID());
        if (this.rewarded.size() > REMEMBERED_PLAYERS) {
            this.rewarded.remove(this.rewarded.iterator().next());
        }
        this.connected.remove(player.getUUID());
        this.dirty = true;
    }

    private void refuse(ServerLevel level, BlockPos pos, SoundEvent sound) {
        if (level.getGameTime() >= this.lastFail + 15L) {
            this.lastFail = level.getGameTime();
            level.playSound(null, pos, sound, SoundSource.BLOCKS, 1.0F, 1.0F);
        }
    }

    // --- client -------------------------------------------------------------------------------------------------

    public static void clientTick(Level level, BlockPos pos, BlockState state, VaultBlockEntity vault) {
        RandomSource random = level.random;
        vault.lastSpin = vault.spin;
        vault.spin = Mth.wrapDegrees(vault.spin + 10.0F);
        if (level.getGameTime() % 20L == 0L) {
            vault.showConnections(level, pos, state.getValue(VaultBlock.FACING));
        }
        boolean awake = !vault.shown.isEmpty();
        if (random.nextFloat() <= 0.5F) {
            Vec3 at = insideCage(pos, random);
            level.addParticle(ParticleTypes.SMOKE, at.x, at.y, at.z, 0.0D, 0.0D, 0.0D);
            if (awake) {
                level.addParticle(state.getValue(VaultBlock.OMINOUS) ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.SMALL_FLAME, at.x, at.y, at.z, 0.0D, 0.0D, 0.0D);
            }
        }
        if (awake && random.nextFloat() <= 0.02F) {
            Later.playLocalSound(level, pos, ModSounds.VAULT_AMBIENT.get(), SoundSource.BLOCKS, random.nextFloat() * 0.25F + 0.75F, random.nextFloat() + 0.5F, false);
        }
    }

    public static Vec3 insideCage(BlockPos pos, RandomSource random) {
        return Vec3.atLowerCornerOf(pos).add(Mth.nextDouble(random, 0.1D, 0.9D), Mth.nextDouble(random, 0.25D, 0.75D), Mth.nextDouble(random, 0.1D, 0.9D));
    }

    /** Sparks fly from the players to the keyhole. */
    public void showConnections(Level level, BlockPos pos, Direction facing) {
        RandomSource random = level.random;
        Vec3 keyhole = Vec3.atBottomCenterOf(pos).add(facing.getStepX() * 0.5D, 1.75D, facing.getStepZ() * 0.5D);
        for (UUID id : this.connected) {
            Player player = level.getPlayerByUUID(id);
            if (player == null || player.blockPosition().distSqr(pos) > Mth.square(this.deactivationRange)) {
                continue;
            }
            Vec3 way = keyhole.vectorTo(player.position().add(0.0D, player.getBbHeight() / 2.0F, 0.0D));
            for (int i = Mth.nextInt(random, 2, 5); i > 0; i--) {
                level.addParticle(ModParticles.VAULT_CONNECTION.get(), keyhole.x, keyhole.y, keyhole.z,
                        way.x + random.nextFloat() - 0.5F, way.y + random.nextFloat() - 0.5F, way.z + random.nextFloat() - 0.5F);
            }
        }
    }

    public float getSpin(float partialTick) {
        return Mth.rotLerp(partialTick, this.lastSpin, this.spin);
    }

    // --- data ---------------------------------------------------------------------------------------------------

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        if (tag.contains("config", Tag.TAG_COMPOUND)) {
            CompoundTag config = tag.getCompound("config");
            this.lootTable = table(config, "loot_table");
            this.shownTable = table(config, "override_loot_table_to_display");
            this.key = ItemStack.of(config.getCompound("key_item"));
            this.activationRange = config.contains("activation_range", Tag.TAG_ANY_NUMERIC) ? config.getDouble("activation_range") : 4.0D;
            this.deactivationRange = config.contains("deactivation_range", Tag.TAG_ANY_NUMERIC) ? config.getDouble("deactivation_range") : 4.5D;
        }
        if (tag.contains("server_data", Tag.TAG_COMPOUND)) {
            CompoundTag server = tag.getCompound("server_data");
            readIds(server, "rewarded_players", this.rewarded);
            this.resumesAt = server.getLong("state_updating_resumes_at");
            this.ejections = server.getInt("total_ejections_needed");
            this.toEject.clear();
            for (Tag item : server.getList("items_to_eject", Tag.TAG_COMPOUND)) {
                this.toEject.add(ItemStack.of((CompoundTag) item));
            }
        } else if (tag.contains("rewarded_players", Tag.TAG_LIST)) {
            // The first versions of the mod wrote the players here.
            this.rewarded.clear();
            for (Tag id : tag.getList("rewarded_players", Tag.TAG_STRING)) {
                this.rewarded.add(UUID.fromString(id.getAsString()));
            }
        }
        if (tag.contains("shared_data", Tag.TAG_COMPOUND)) {
            CompoundTag shared = tag.getCompound("shared_data");
            this.shown = ItemStack.of(shared.getCompound("display_item"));
            readIds(shared, "connected_players", this.connected);
            this.deactivationRange = shared.contains("connected_particles_range", Tag.TAG_ANY_NUMERIC) ? shared.getDouble("connected_particles_range") : this.deactivationRange;
        }
    }

    @Nullable
    private static ResourceLocation table(CompoundTag tag, String key) {
        return tag.contains(key, Tag.TAG_STRING) ? new ResourceLocation(tag.getString(key)) : null;
    }

    private static void readIds(CompoundTag tag, String key, Collection<UUID> ids) {
        ids.clear();
        for (Tag id : tag.getList(key, Tag.TAG_INT_ARRAY)) {
            ids.add(NbtUtils.loadUUID(id));
        }
    }

    private static ListTag writeIds(Collection<UUID> ids) {
        ListTag list = new ListTag();
        ids.forEach(id -> list.add(NbtUtils.createUUID(id)));
        return list;
    }

    private CompoundTag shared() {
        CompoundTag shared = new CompoundTag();
        if (!this.shown.isEmpty()) {
            shared.put("display_item", this.shown.save(new CompoundTag()));
        }
        shared.put("connected_players", writeIds(this.connected));
        shared.putDouble("connected_particles_range", this.deactivationRange);
        return shared;
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        CompoundTag config = new CompoundTag();
        if (this.lootTable != null) {
            config.putString("loot_table", this.lootTable.toString());
        }
        if (this.shownTable != null) {
            config.putString("override_loot_table_to_display", this.shownTable.toString());
        }
        if (!this.key.isEmpty()) {
            config.put("key_item", this.key.save(new CompoundTag()));
        }
        config.putDouble("activation_range", this.activationRange);
        config.putDouble("deactivation_range", this.deactivationRange);
        tag.put("config", config);
        CompoundTag server = new CompoundTag();
        server.put("rewarded_players", writeIds(this.rewarded));
        server.putLong("state_updating_resumes_at", this.resumesAt);
        server.putInt("total_ejections_needed", this.ejections);
        ListTag items = new ListTag();
        this.toEject.forEach(stack -> items.add(stack.save(new CompoundTag())));
        server.put("items_to_eject", items);
        tag.put("server_data", server);
        tag.put("shared_data", this.shared());
    }

    @Override
    public CompoundTag getUpdateTag() {
        CompoundTag tag = new CompoundTag();
        tag.put("shared_data", this.shared());
        return tag;
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
