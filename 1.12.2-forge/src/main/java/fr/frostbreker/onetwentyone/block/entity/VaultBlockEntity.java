package fr.frostbreker.onetwentyone.block.entity;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.block.VaultBlock;
import fr.frostbreker.onetwentyone.block.VaultState;
import fr.frostbreker.onetwentyone.common.compat.C;
import fr.frostbreker.onetwentyone.common.compat.ParticleTypes;
import fr.frostbreker.onetwentyone.compat.SyncedTileEntity;
import fr.frostbreker.onetwentyone.init.ModItems;
import fr.frostbreker.onetwentyone.init.ModParticles;
import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.trial.ChamberLoot;
import fr.frostbreker.onetwentyone.trial.TrialEvents;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.nbt.NBTUtil;
import net.minecraft.stats.StatList;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ITickable;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.util.Constants;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.UUID;

public class VaultBlockEntity extends SyncedTileEntity implements ITickable {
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

    private boolean ominous;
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
        super();
    }

    public boolean isOminous() {
        return this.ominous;
    }

    /** The metadata of the block has no room for it. */
    public void setOminous(boolean ominous) {
        this.ominous = ominous;
        this.markDirty();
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
    public void update() {
        if (!C.isStillOn(this, VaultBlock.class)) {
            return;
        }
        if (this.world.isRemote) {
            clientTick(this.world, this.pos, C.stateOf(this), this);
        } else {
            serverTick(this.world, this.pos, C.stateOf(this), this);
        }
    }

    public static void serverTick(World level, BlockPos pos, IBlockState state, VaultBlockEntity vault) {
        vault.tick((WorldServer) level, pos, state);
    }

    private void tick(WorldServer level, BlockPos pos, IBlockState state) {
        VaultState now = state.getValue(VaultBlock.STATE);
        if (level.getTotalWorldTime() % 20L == 0L && now == VaultState.ACTIVE) {
            this.showRandomItem(level, pos);
        }
        if (level.getTotalWorldTime() >= this.resumesAt) {
            VaultState next = this.nextState(level, pos, now);
            if (next != now) {
                this.changeState(level, pos, state, next);
            }
        }
        if (this.dirty) {
            this.dirty = false;
            this.markDirty();
            level.notifyBlockUpdate(pos, state, C.stateOf(this), 2);
        }
    }

    private VaultState nextState(WorldServer level, BlockPos pos, VaultState state) {
        this.resumesAt = level.getTotalWorldTime() + 20L;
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
                float progress = this.ejections == 1 ? 1.0F : 1.0F - (float) (this.toEject.size() - 1.0F) / (this.ejections - 1.0F);
                Later.eject(level, this.toEject.remove(this.toEject.size() - 1), C.atBottomCenterOf(pos).add(0.0D, 1.2D, 0.0D));
                TrialEvents.send(level, TrialEvents.VAULT_EJECT_ITEM, pos, 0);
                level.playSound(null, pos, ModSounds.VAULT_EJECT_ITEM.get(), SoundCategory.BLOCKS, 1.0F, 0.8F + 0.4F * progress);
                this.show(this.toEject.isEmpty() ? ItemStack.EMPTY : this.toEject.get(this.toEject.size() - 1));
                this.markDirty();
                return state;
        }
    }

    /** The vault wakes only for players who have not had its treasure. */
    private VaultState connect(WorldServer level, BlockPos pos, double range) {
        Set<UUID> near = new LinkedHashSet<>();
        for (EntityPlayer player : level.getPlayers(EntityPlayer.class, player -> !player.isSpectator() && C.closerThan(player.getPosition(), pos, range))) {
            if (!this.rewarded.contains(player.getUniqueID())) {
                near.add(player.getUniqueID());
            }
        }
        if (!this.connected.equals(near)) {
            this.connected.clear();
            this.connected.addAll(near);
            this.dirty = true;
        }
        return near.isEmpty() ? VaultState.INACTIVE : VaultState.ACTIVE;
    }

    private void changeState(WorldServer level, BlockPos pos, IBlockState state, VaultState next) {
        VaultState before = state.getValue(VaultBlock.STATE);
        int ominous = this.isOminous() ? 1 : 0;
        level.setBlockState(pos, state.withProperty(VaultBlock.STATE, next), 3);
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
        this.markDirty();
    }

    private void show(ItemStack stack) {
        if (!ItemStack.areItemStacksEqual(this.shown, stack)) {
            this.shown = stack.copy();
            this.dirty = true;
        }
    }

    private void showRandomItem(WorldServer level, BlockPos pos) {
        List<ItemStack> items = ChamberLoot.rollVault(level, this.shownTable != null ? this.shownTable : this.lootTable(), null);
        this.show(items.isEmpty() ? ItemStack.EMPTY : items.get(level.rand.nextInt(items.size())));
    }

    public void tryInsertKey(WorldServer level, IBlockState state, EntityPlayer player, ItemStack stack) {
        BlockPos pos = this.pos;
        ItemStack wanted = this.key();
        if (!Later.isSameItemSameTags(stack, wanted) || stack.getCount() < wanted.getCount()) {
            this.refuse(level, pos, ModSounds.VAULT_INSERT_ITEM_FAIL.get());
            return;
        }
        if (this.rewarded.contains(player.getUniqueID())) {
            this.refuse(level, pos, ModSounds.VAULT_REJECT_REWARDED_PLAYER.get());
            return;
        }
        List<ItemStack> items = ChamberLoot.rollVault(level, this.lootTable(), player);
        if (items.isEmpty()) {
            return;
        }
        player.addStat(StatList.getObjectUseStats(stack.getItem()));
        if (!player.capabilities.isCreativeMode) {
            stack.shrink(wanted.getCount());
        }
        this.toEject.clear();
        this.toEject.addAll(items);
        this.ejections = items.size();
        this.show(items.get(items.size() - 1));
        this.resumesAt = level.getTotalWorldTime() + UNLOCKING_TICKS;
        this.changeState(level, pos, state, VaultState.UNLOCKING);
        this.rewarded.add(player.getUniqueID());
        if (this.rewarded.size() > REMEMBERED_PLAYERS) {
            this.rewarded.remove(this.rewarded.iterator().next());
        }
        this.connected.remove(player.getUniqueID());
        this.dirty = true;
    }

    private void refuse(WorldServer level, BlockPos pos, SoundEvent sound) {
        if (level.getTotalWorldTime() >= this.lastFail + 15L) {
            this.lastFail = level.getTotalWorldTime();
            level.playSound(null, pos, sound, SoundCategory.BLOCKS, 1.0F, 1.0F);
        }
    }

    // --- client -------------------------------------------------------------------------------------------------

    public static void clientTick(World level, BlockPos pos, IBlockState state, VaultBlockEntity vault) {
        Random random = level.rand;
        vault.lastSpin = vault.spin;
        vault.spin = MathHelper.wrapDegrees(vault.spin + 10.0F);
        if (level.getTotalWorldTime() % 20L == 0L) {
            vault.showConnections(level, pos, state.getValue(VaultBlock.FACING));
        }
        boolean awake = !vault.shown.isEmpty();
        if (random.nextFloat() <= 0.5F) {
            Vec3d at = insideCage(pos, random);
            C.addParticle(level, ParticleTypes.SMOKE, at.x, at.y, at.z, 0.0D, 0.0D, 0.0D);
            if (awake) {
                C.addParticle(level, state.getValue(VaultBlock.OMINOUS) ? ParticleTypes.SOUL_FIRE_FLAME : ModParticles.SMALL_FLAME, at.x, at.y, at.z, 0.0D, 0.0D, 0.0D);
            }
        }
        if (awake && random.nextFloat() <= 0.02F) {
            Later.playLocalSound(level, pos, ModSounds.VAULT_AMBIENT.get(), SoundCategory.BLOCKS, random.nextFloat() * 0.25F + 0.75F, random.nextFloat() + 0.5F, false);
        }
    }

    public static Vec3d insideCage(BlockPos pos, Random random) {
        return new Vec3d(pos).add(MathHelper.nextDouble(random, 0.1D, 0.9D), MathHelper.nextDouble(random, 0.25D, 0.75D), MathHelper.nextDouble(random, 0.1D, 0.9D));
    }

    /** Sparks fly from the players to the keyhole. */
    public void showConnections(World level, BlockPos pos, EnumFacing facing) {
        Random random = level.rand;
        Vec3d keyhole = C.atBottomCenterOf(pos).add(facing.getXOffset() * 0.5D, 1.75D, facing.getZOffset() * 0.5D);
        for (UUID id : this.connected) {
            EntityPlayer player = level.getPlayerEntityByUUID(id);
            if (player == null || player.getDistanceSq(pos) > Later.square(this.deactivationRange)) {
                continue;
            }
            Vec3d way = player.getPositionVector().add(0.0D, player.height / 2.0F, 0.0D).subtract(keyhole);
            for (int i = MathHelper.getInt(random, 2, 5); i > 0; i--) {
                C.addParticle(level, ModParticles.VAULT_CONNECTION.get(), keyhole.x, keyhole.y, keyhole.z,
                        way.x + random.nextFloat() - 0.5F, way.y + random.nextFloat() - 0.5F, way.z + random.nextFloat() - 0.5F);
            }
        }
    }

    public float getSpin(float partialTick) {
        return C.rotLerp(partialTick, this.lastSpin, this.spin);
    }

    // --- data ---------------------------------------------------------------------------------------------------

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        if (tag.hasKey("ominous")) {
            this.ominous = tag.getBoolean("ominous");
        }
        if (tag.hasKey("config", Constants.NBT.TAG_COMPOUND)) {
            NBTTagCompound config = tag.getCompoundTag("config");
            this.lootTable = table(config, "loot_table");
            this.shownTable = table(config, "override_loot_table_to_display");
            this.key = new ItemStack(config.getCompoundTag("key_item"));
            this.activationRange = config.hasKey("activation_range", Constants.NBT.TAG_ANY_NUMERIC) ? config.getDouble("activation_range") : 4.0D;
            this.deactivationRange = config.hasKey("deactivation_range", Constants.NBT.TAG_ANY_NUMERIC) ? config.getDouble("deactivation_range") : 4.5D;
        }
        if (tag.hasKey("server_data", Constants.NBT.TAG_COMPOUND)) {
            NBTTagCompound server = tag.getCompoundTag("server_data");
            readIds(server, "rewarded_players", this.rewarded);
            this.resumesAt = server.getLong("state_updating_resumes_at");
            this.ejections = server.getInteger("total_ejections_needed");
            this.toEject.clear();
            for (NBTBase item : server.getTagList("items_to_eject", Constants.NBT.TAG_COMPOUND)) {
                this.toEject.add(new ItemStack((NBTTagCompound) item));
            }
        } else if (tag.hasKey("rewarded_players", Constants.NBT.TAG_LIST)) {
            // The first versions of the mod wrote the players here.
            this.rewarded.clear();
            for (NBTBase id : tag.getTagList("rewarded_players", Constants.NBT.TAG_STRING)) {
                this.rewarded.add(UUID.fromString(((NBTTagString) id).getString()));
            }
        }
        if (tag.hasKey("shared_data", Constants.NBT.TAG_COMPOUND)) {
            NBTTagCompound shared = tag.getCompoundTag("shared_data");
            this.shown = new ItemStack(shared.getCompoundTag("display_item"));
            readIds(shared, "connected_players", this.connected);
            this.deactivationRange = shared.hasKey("connected_particles_range", Constants.NBT.TAG_ANY_NUMERIC) ? shared.getDouble("connected_particles_range") : this.deactivationRange;
        }
    }

    @Nullable
    private static ResourceLocation table(NBTTagCompound tag, String key) {
        return tag.hasKey(key, Constants.NBT.TAG_STRING) ? new ResourceLocation(tag.getString(key)) : null;
    }

    private static void readIds(NBTTagCompound tag, String key, Collection<UUID> ids) {
        ids.clear();
        for (NBTBase id : tag.getTagList(key, Constants.NBT.TAG_COMPOUND)) {
            ids.add(NBTUtil.getUUIDFromTag((NBTTagCompound) id));
        }
    }

    private static NBTTagList writeIds(Collection<UUID> ids) {
        NBTTagList list = new NBTTagList();
        ids.forEach(id -> list.appendTag(NBTUtil.createUUIDTag(id)));
        return list;
    }

    private NBTTagCompound shared() {
        NBTTagCompound shared = new NBTTagCompound();
        if (!this.shown.isEmpty()) {
            shared.setTag("display_item", this.shown.writeToNBT(new NBTTagCompound()));
        }
        shared.setTag("connected_players", writeIds(this.connected));
        shared.setDouble("connected_particles_range", this.deactivationRange);
        return shared;
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        tag.setBoolean("ominous", this.ominous);
        NBTTagCompound config = new NBTTagCompound();
        if (this.lootTable != null) {
            config.setString("loot_table", this.lootTable.toString());
        }
        if (this.shownTable != null) {
            config.setString("override_loot_table_to_display", this.shownTable.toString());
        }
        if (!this.key.isEmpty()) {
            config.setTag("key_item", this.key.writeToNBT(new NBTTagCompound()));
        }
        config.setDouble("activation_range", this.activationRange);
        config.setDouble("deactivation_range", this.deactivationRange);
        tag.setTag("config", config);
        NBTTagCompound server = new NBTTagCompound();
        server.setTag("rewarded_players", writeIds(this.rewarded));
        server.setLong("state_updating_resumes_at", this.resumesAt);
        server.setInteger("total_ejections_needed", this.ejections);
        NBTTagList items = new NBTTagList();
        this.toEject.forEach(stack -> items.appendTag(stack.writeToNBT(new NBTTagCompound())));
        server.setTag("items_to_eject", items);
        tag.setTag("server_data", server);
        tag.setTag("shared_data", this.shared());
        return tag;
    }

    @Override
    public NBTTagCompound getUpdateTag() {
        NBTTagCompound tag = new NBTTagCompound();
        tag.setTag("shared_data", this.shared());
        return tag;
    }
}
