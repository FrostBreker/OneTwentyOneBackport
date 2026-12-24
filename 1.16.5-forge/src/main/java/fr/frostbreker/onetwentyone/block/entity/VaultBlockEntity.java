package fr.frostbreker.onetwentyone.block.entity;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.block.VaultBlock;
import fr.frostbreker.onetwentyone.block.VaultState;
import fr.frostbreker.onetwentyone.compat.Cliffs;
import fr.frostbreker.onetwentyone.compat.SyncedTileEntity;
import fr.frostbreker.onetwentyone.init.ModBlockEntities;
import fr.frostbreker.onetwentyone.init.ModItems;
import fr.frostbreker.onetwentyone.init.ModParticles;
import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.trial.ChamberLoot;
import fr.frostbreker.onetwentyone.trial.TrialEvents;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.block.BlockState;
import net.minecraft.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.nbt.INBT;
import net.minecraft.nbt.ListNBT;
import net.minecraft.nbt.NBTUtil;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.stats.Stats;
import net.minecraft.tileentity.ITickableTileEntity;
import net.minecraft.util.Direction;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.common.util.Constants;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.UUID;

public class VaultBlockEntity extends SyncedTileEntity implements ITickableTileEntity {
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

    public VaultBlockEntity() {
        super(ModBlockEntities.VAULT.get());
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

    @Override
    public void tick() {
        if (this.level.isClientSide) {
            clientTick(this.level, this.worldPosition, this.getBlockState(), this);
        } else {
            serverTick(this.level, this.worldPosition, this.getBlockState(), this);
        }
    }

    public static void serverTick(World level, BlockPos pos, BlockState state, VaultBlockEntity vault) {
        vault.tick((ServerWorld) level, pos, state);
    }

    private void tick(ServerWorld level, BlockPos pos, BlockState state) {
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

    private VaultState nextState(ServerWorld level, BlockPos pos, VaultState state) {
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
                float progress = this.ejections == 1 ? 1.0F : 1.0F - (float) MathHelper.inverseLerp(this.toEject.size(), 1.0F, this.ejections);
                DefaultDispenseItemBehavior.spawnItem(level, this.toEject.remove(this.toEject.size() - 1), 2, Direction.UP, Vector3d.atBottomCenterOf(pos).add(0.0D, 1.2D, 0.0D));
                TrialEvents.send(level, TrialEvents.VAULT_EJECT_ITEM, pos, 0);
                level.playSound(null, pos, ModSounds.VAULT_EJECT_ITEM.get(), SoundCategory.BLOCKS, 1.0F, 0.8F + 0.4F * progress);
                this.show(this.toEject.isEmpty() ? ItemStack.EMPTY : this.toEject.get(this.toEject.size() - 1));
                this.setChanged();
                return state;
        }
    }

    /** The vault wakes only for players who have not had its treasure. */
    private VaultState connect(ServerWorld level, BlockPos pos, double range) {
        Set<UUID> near = new LinkedHashSet<>();
        for (PlayerEntity player : level.getPlayers(player -> !player.isSpectator() && player.blockPosition().closerThan(pos, range))) {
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

    private void changeState(ServerWorld level, BlockPos pos, BlockState state, VaultState next) {
        VaultState before = state.getValue(VaultBlock.STATE);
        int ominous = this.isOminous() ? 1 : 0;
        level.setBlock(pos, state.setValue(VaultBlock.STATE, next), 3);
        if (before == VaultState.EJECTING) {
            level.playSound(null, pos, ModSounds.VAULT_CLOSE_SHUTTER.get(), SoundCategory.BLOCKS, 1.0F, 1.0F);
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
            case UNLOCKING -> level.playSound(null, pos, ModSounds.VAULT_INSERT_ITEM.get(), SoundCategory.BLOCKS, 1.0F, 1.0F);
            case EJECTING -> level.playSound(null, pos, ModSounds.VAULT_OPEN_SHUTTER.get(), SoundCategory.BLOCKS, 1.0F, 1.0F);
        }
        this.setChanged();
    }

    private void show(ItemStack stack) {
        if (!ItemStack.matches(this.shown, stack)) {
            this.shown = stack.copy();
            this.dirty = true;
        }
    }

    private void showRandomItem(ServerWorld level, BlockPos pos) {
        List<ItemStack> items = ChamberLoot.rollVault(level, this.shownTable != null ? this.shownTable : this.lootTable(), pos, null);
        this.show(items.isEmpty() ? ItemStack.EMPTY : items.get(level.random.nextInt(items.size())));
    }

    public void tryInsertKey(ServerWorld level, BlockState state, PlayerEntity player, ItemStack stack) {
        BlockPos pos = this.worldPosition;
        ItemStack wanted = this.key();
        if (!Later.isSameItemSameTags(stack, wanted) || stack.getCount() < wanted.getCount()) {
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
        if (!player.abilities.instabuild) {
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

    private void refuse(ServerWorld level, BlockPos pos, SoundEvent sound) {
        if (level.getGameTime() >= this.lastFail + 15L) {
            this.lastFail = level.getGameTime();
            level.playSound(null, pos, sound, SoundCategory.BLOCKS, 1.0F, 1.0F);
        }
    }

    // --- client -------------------------------------------------------------------------------------------------

    public static void clientTick(World level, BlockPos pos, BlockState state, VaultBlockEntity vault) {
        Random random = level.random;
        vault.lastSpin = vault.spin;
        vault.spin = MathHelper.wrapDegrees(vault.spin + 10.0F);
        if (level.getGameTime() % 20L == 0L) {
            vault.showConnections(level, pos, state.getValue(VaultBlock.FACING));
        }
        boolean awake = !vault.shown.isEmpty();
        if (random.nextFloat() <= 0.5F) {
            Vector3d at = insideCage(pos, random);
            level.addParticle(ParticleTypes.SMOKE, at.x, at.y, at.z, 0.0D, 0.0D, 0.0D);
            if (awake) {
                level.addParticle(state.getValue(VaultBlock.OMINOUS) ? ParticleTypes.SOUL_FIRE_FLAME : Cliffs.particle("small_flame", ParticleTypes.FLAME), at.x, at.y, at.z, 0.0D, 0.0D, 0.0D);
            }
        }
        if (awake && random.nextFloat() <= 0.02F) {
            Later.playLocalSound(level, pos, ModSounds.VAULT_AMBIENT.get(), SoundCategory.BLOCKS, random.nextFloat() * 0.25F + 0.75F, random.nextFloat() + 0.5F, false);
        }
    }

    public static Vector3d insideCage(BlockPos pos, Random random) {
        return Vector3d.atLowerCornerOf(pos).add(MathHelper.nextDouble(random, 0.1D, 0.9D), MathHelper.nextDouble(random, 0.25D, 0.75D), MathHelper.nextDouble(random, 0.1D, 0.9D));
    }

    /** Sparks fly from the players to the keyhole. */
    public void showConnections(World level, BlockPos pos, Direction facing) {
        Random random = level.random;
        Vector3d keyhole = Vector3d.atBottomCenterOf(pos).add(facing.getStepX() * 0.5D, 1.75D, facing.getStepZ() * 0.5D);
        for (UUID id : this.connected) {
            PlayerEntity player = level.getPlayerByUUID(id);
            if (player == null || player.blockPosition().distSqr(pos) > Later.square(this.deactivationRange)) {
                continue;
            }
            Vector3d way = keyhole.vectorTo(player.position().add(0.0D, player.getBbHeight() / 2.0F, 0.0D));
            for (int i = MathHelper.nextInt(random, 2, 5); i > 0; i--) {
                level.addParticle(ModParticles.VAULT_CONNECTION.get(), keyhole.x, keyhole.y, keyhole.z,
                        way.x + random.nextFloat() - 0.5F, way.y + random.nextFloat() - 0.5F, way.z + random.nextFloat() - 0.5F);
            }
        }
    }

    public float getSpin(float partialTick) {
        return MathHelper.rotLerp(partialTick, this.lastSpin, this.spin);
    }

    // --- data ---------------------------------------------------------------------------------------------------

    @Override
    public void load(BlockState state, CompoundNBT tag) {
        super.load(state, tag);
        if (tag.contains("config", Constants.NBT.TAG_COMPOUND)) {
            CompoundNBT config = tag.getCompound("config");
            this.lootTable = table(config, "loot_table");
            this.shownTable = table(config, "override_loot_table_to_display");
            this.key = ItemStack.of(config.getCompound("key_item"));
            this.activationRange = config.contains("activation_range", Constants.NBT.TAG_ANY_NUMERIC) ? config.getDouble("activation_range") : 4.0D;
            this.deactivationRange = config.contains("deactivation_range", Constants.NBT.TAG_ANY_NUMERIC) ? config.getDouble("deactivation_range") : 4.5D;
        }
        if (tag.contains("server_data", Constants.NBT.TAG_COMPOUND)) {
            CompoundNBT server = tag.getCompound("server_data");
            readIds(server, "rewarded_players", this.rewarded);
            this.resumesAt = server.getLong("state_updating_resumes_at");
            this.ejections = server.getInt("total_ejections_needed");
            this.toEject.clear();
            for (INBT item : server.getList("items_to_eject", Constants.NBT.TAG_COMPOUND)) {
                this.toEject.add(ItemStack.of((CompoundNBT) item));
            }
        } else if (tag.contains("rewarded_players", Constants.NBT.TAG_LIST)) {
            // The first versions of the mod wrote the players here.
            this.rewarded.clear();
            for (INBT id : tag.getList("rewarded_players", Constants.NBT.TAG_STRING)) {
                this.rewarded.add(UUID.fromString(id.getAsString()));
            }
        }
        if (tag.contains("shared_data", Constants.NBT.TAG_COMPOUND)) {
            CompoundNBT shared = tag.getCompound("shared_data");
            this.shown = ItemStack.of(shared.getCompound("display_item"));
            readIds(shared, "connected_players", this.connected);
            this.deactivationRange = shared.contains("connected_particles_range", Constants.NBT.TAG_ANY_NUMERIC) ? shared.getDouble("connected_particles_range") : this.deactivationRange;
        }
    }

    @Nullable
    private static ResourceLocation table(CompoundNBT tag, String key) {
        return tag.contains(key, Constants.NBT.TAG_STRING) ? new ResourceLocation(tag.getString(key)) : null;
    }

    private static void readIds(CompoundNBT tag, String key, Collection<UUID> ids) {
        ids.clear();
        for (INBT id : tag.getList(key, Constants.NBT.TAG_INT_ARRAY)) {
            ids.add(NBTUtil.loadUUID(id));
        }
    }

    private static ListNBT writeIds(Collection<UUID> ids) {
        ListNBT list = new ListNBT();
        ids.forEach(id -> list.add(NBTUtil.createUUID(id)));
        return list;
    }

    private CompoundNBT shared() {
        CompoundNBT shared = new CompoundNBT();
        if (!this.shown.isEmpty()) {
            shared.put("display_item", this.shown.save(new CompoundNBT()));
        }
        shared.put("connected_players", writeIds(this.connected));
        shared.putDouble("connected_particles_range", this.deactivationRange);
        return shared;
    }

    @Override
    public CompoundNBT save(CompoundNBT tag) {
        super.save(tag);
        CompoundNBT config = new CompoundNBT();
        if (this.lootTable != null) {
            config.putString("loot_table", this.lootTable.toString());
        }
        if (this.shownTable != null) {
            config.putString("override_loot_table_to_display", this.shownTable.toString());
        }
        if (!this.key.isEmpty()) {
            config.put("key_item", this.key.save(new CompoundNBT()));
        }
        config.putDouble("activation_range", this.activationRange);
        config.putDouble("deactivation_range", this.deactivationRange);
        tag.put("config", config);
        CompoundNBT server = new CompoundNBT();
        server.put("rewarded_players", writeIds(this.rewarded));
        server.putLong("state_updating_resumes_at", this.resumesAt);
        server.putInt("total_ejections_needed", this.ejections);
        ListNBT items = new ListNBT();
        this.toEject.forEach(stack -> items.add(stack.save(new CompoundNBT())));
        server.put("items_to_eject", items);
        tag.put("server_data", server);
        tag.put("shared_data", this.shared());
        return tag;
    }

    @Override
    public CompoundNBT getUpdateTag() {
        CompoundNBT tag = new CompoundNBT();
        tag.put("shared_data", this.shared());
        return tag;
    }
}
