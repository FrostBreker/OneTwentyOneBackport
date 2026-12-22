package fr.frostbreker.onetwentyone.block.tile;

import fr.frostbreker.onetwentyone.block.BlockVault;
import fr.frostbreker.onetwentyone.block.VaultState;
import fr.frostbreker.onetwentyone.init.ModItems;
import fr.frostbreker.onetwentyone.init.ModSounds;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.play.server.SPacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.ITickable;
import net.minecraft.util.SoundCategory;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.util.Constants;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Vanilla 1.21 vault logic: activates when an unrewarded player is within 4 blocks,
 * unlocks with the matching key (14 ticks), then ejects the rolled loot one item every 20 ticks.
 */
public class TileEntityVault extends TileEntity implements ITickable {
    private static final double ACTIVATION_RANGE_SQ = 4.0D * 4.0D;
    private static final double DEACTIVATION_RANGE_SQ = 4.5D * 4.5D;
    private static final int UPDATE_RATE = 20;
    private static final int UNLOCKING_DELAY = 14;
    private static final int EJECT_DELAY = 20;
    private static final int DISPLAY_CYCLE = 20;

    private final Set<UUID> rewardedPlayers = new HashSet<>();
    private final List<ItemStack> itemsToEject = new ArrayList<>();
    private VaultState vaultState = VaultState.INACTIVE;
    private int totalEjections;
    private long stateUpdatingResumesAt;
    private ItemStack displayItem = ItemStack.EMPTY;
    private long nextDisplayCycle;

    public VaultState getVaultState() {
        return vaultState;
    }

    public ItemStack getDisplayItem() {
        return displayItem;
    }

    @Override
    public void update() {
        if (world == null || world.isRemote) return;
        IBlockState state = world.getBlockState(pos);
        if (!(state.getBlock() instanceof BlockVault)) return;
        boolean ominous = state.getValue(BlockVault.OMINOUS);
        long now = world.getTotalWorldTime();

        if (vaultState != VaultState.INACTIVE && now >= nextDisplayCycle) {
            nextDisplayCycle = now + DISPLAY_CYCLE;
            if (vaultState == VaultState.ACTIVE) {
                setDisplay(VaultRewards.displayItem(world.rand, ominous));
            }
        }

        if (now < stateUpdatingResumesAt) {
            return;
        }
        VaultState next = vaultState;
        switch (vaultState) {
            case INACTIVE:
                next = hasNearbyUnrewardedPlayer(ACTIVATION_RANGE_SQ) ? VaultState.ACTIVE : VaultState.INACTIVE;
                stateUpdatingResumesAt = now + UPDATE_RATE;
                break;
            case ACTIVE:
                next = hasNearbyUnrewardedPlayer(DEACTIVATION_RANGE_SQ) ? VaultState.ACTIVE : VaultState.INACTIVE;
                stateUpdatingResumesAt = now + UPDATE_RATE;
                break;
            case UNLOCKING:
                next = VaultState.EJECTING;
                stateUpdatingResumesAt = now + EJECT_DELAY;
                break;
            case EJECTING:
                if (itemsToEject.isEmpty()) {
                    setDisplay(ItemStack.EMPTY);
                    next = hasNearbyUnrewardedPlayer(DEACTIVATION_RANGE_SQ) ? VaultState.ACTIVE : VaultState.INACTIVE;
                    stateUpdatingResumesAt = now + UPDATE_RATE;
                } else {
                    float progress = 1.0F - (itemsToEject.size() - 1) / (float) Math.max(1, totalEjections);
                    ItemStack item = itemsToEject.remove(0);
                    setDisplay(item);
                    eject(state, item, progress);
                    stateUpdatingResumesAt = now + EJECT_DELAY;
                    markDirty();
                }
                break;
        }
        if (next != vaultState) {
            VaultState prev = vaultState;
            vaultState = next;
            onTransition(prev, next);
            syncBlock();
        }
    }

    private void onTransition(VaultState from, VaultState to) {
        if (from == VaultState.INACTIVE && to == VaultState.ACTIVE) {
            world.playSound(null, pos, ModSounds.VAULT_ACTIVATE, SoundCategory.BLOCKS, 1.0F, 1.0F);
            spawnParticles(EnumParticleTypes.FLAME, 20, 0.3D);
        } else if (to == VaultState.INACTIVE) {
            world.playSound(null, pos, ModSounds.VAULT_DEACTIVATE, SoundCategory.BLOCKS, 1.0F, 1.0F);
            spawnParticles(EnumParticleTypes.SMOKE_NORMAL, 20, 0.3D);
            setDisplay(ItemStack.EMPTY);
        } else if (to == VaultState.EJECTING) {
            world.playSound(null, pos, ModSounds.VAULT_OPEN, SoundCategory.BLOCKS, 1.0F, 1.0F);
        } else if (from == VaultState.EJECTING) {
            world.playSound(null, pos, ModSounds.VAULT_CLOSE_SHUTTER, SoundCategory.BLOCKS, 1.0F, 1.0F);
        }
    }

    private void spawnParticles(EnumParticleTypes type, int count, double spread) {
        if (world instanceof WorldServer) {
            ((WorldServer) world).spawnParticle(type, pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D,
                    count, spread, spread, spread, 0.0D);
        }
    }

    private boolean hasNearbyUnrewardedPlayer(double rangeSq) {
        double cx = pos.getX() + 0.5D;
        double cy = pos.getY() + 0.5D;
        double cz = pos.getZ() + 0.5D;
        for (EntityPlayer p : world.playerEntities) {
            if (!p.isSpectator() && p.isEntityAlive()
                    && p.getDistanceSq(cx, cy, cz) <= rangeSq
                    && !rewardedPlayers.contains(p.getUniqueID())) {
                return true;
            }
        }
        return false;
    }

    public boolean tryInsertKey(World world, IBlockState state, EntityPlayer player, ItemStack held) {
        if (vaultState != VaultState.ACTIVE || held.isEmpty()) {
            return false;
        }
        boolean ominous = state.getValue(BlockVault.OMINOUS);
        boolean correctKey = ominous ? held.getItem() == ModItems.OMINOUS_TRIAL_KEY : held.getItem() == ModItems.TRIAL_KEY;
        if (!correctKey) {
            world.playSound(null, pos, ModSounds.VAULT_INSERT_ITEM_FAIL, SoundCategory.BLOCKS, 1.0F, 1.0F);
            return false;
        }
        if (rewardedPlayers.contains(player.getUniqueID())) {
            world.playSound(null, pos, ModSounds.VAULT_REJECT, SoundCategory.BLOCKS, 1.0F, 1.0F);
            return false;
        }
        List<ItemStack> loot = VaultRewards.roll(world.rand, ominous);
        if (loot.isEmpty()) {
            world.playSound(null, pos, ModSounds.VAULT_INSERT_ITEM_FAIL, SoundCategory.BLOCKS, 1.0F, 1.0F);
            return false;
        }
        if (!player.capabilities.isCreativeMode) {
            held.shrink(1);
        }
        rewardedPlayers.add(player.getUniqueID());
        itemsToEject.clear();
        itemsToEject.addAll(loot);
        totalEjections = loot.size();
        stateUpdatingResumesAt = world.getTotalWorldTime() + UNLOCKING_DELAY;
        vaultState = VaultState.UNLOCKING;
        world.playSound(null, pos, ModSounds.VAULT_INSERT_ITEM, SoundCategory.BLOCKS, 1.0F, 1.0F);
        syncBlock();
        return true;
    }

    private void eject(IBlockState state, ItemStack stack, float progress) {
        EnumFacing facing = state.getValue(BlockVault.FACING);
        double ox = pos.getX() + 0.5D + facing.getXOffset() * 0.7D;
        double oy = pos.getY() + 0.3D;
        double oz = pos.getZ() + 0.5D + facing.getZOffset() * 0.7D;
        EntityItem ei = new EntityItem(world, ox, oy, oz, stack.copy());
        ei.motionX = facing.getXOffset() * 0.1D + (world.rand.nextDouble() - 0.5D) * 0.05D;
        ei.motionY = 0.1D;
        ei.motionZ = facing.getZOffset() * 0.1D + (world.rand.nextDouble() - 0.5D) * 0.05D;
        world.spawnEntity(ei);
        world.playSound(null, pos, ModSounds.VAULT_EJECT, SoundCategory.BLOCKS, 1.0F, 0.8F + 0.4F * progress);
        if (world instanceof WorldServer) {
            ((WorldServer) world).spawnParticle(EnumParticleTypes.FLAME, ox, oy + 0.2D, oz, 6, 0.1D, 0.1D, 0.1D, 0.0D);
        }
    }

    private void setDisplay(ItemStack stack) {
        if (!ItemStack.areItemStacksEqual(displayItem, stack)) {
            displayItem = stack.copy();
            syncBlock();
        }
    }

    private void syncBlock() {
        markDirty();
        if (world != null) {
            IBlockState state = world.getBlockState(pos);
            world.notifyBlockUpdate(pos, state, state, 3);
            world.checkLight(pos);
        }
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        NBTTagList list = new NBTTagList();
        for (UUID id : rewardedPlayers) list.appendTag(new NBTTagString(id.toString()));
        tag.setTag("rewarded_players", list);
        NBTTagList eject = new NBTTagList();
        for (ItemStack s : itemsToEject) eject.appendTag(s.writeToNBT(new NBTTagCompound()));
        tag.setTag("items_to_eject", eject);
        tag.setInteger("vault_state", vaultState.ordinal());
        tag.setInteger("total_ejections_needed", totalEjections);
        tag.setLong("state_updating_resumes_at", stateUpdatingResumesAt);
        tag.setTag("display_item", displayItem.writeToNBT(new NBTTagCompound()));
        return tag;
    }

    /** Keep the content when only a property of the block changes. */
    @Override
    public boolean shouldRefresh(World world, BlockPos pos, IBlockState oldState, IBlockState newState) {
        return oldState.getBlock() != newState.getBlock();
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        rewardedPlayers.clear();
        NBTTagList list = tag.getTagList("rewarded_players", Constants.NBT.TAG_STRING);
        for (int i = 0; i < list.tagCount(); i++) {
            try { rewardedPlayers.add(UUID.fromString(list.getStringTagAt(i))); } catch (IllegalArgumentException ignored) {}
        }
        itemsToEject.clear();
        NBTTagList eject = tag.getTagList("items_to_eject", Constants.NBT.TAG_COMPOUND);
        for (int i = 0; i < eject.tagCount(); i++) {
            itemsToEject.add(new ItemStack(eject.getCompoundTagAt(i)));
        }
        vaultState = VaultState.byOrdinal(tag.getInteger("vault_state"));
        totalEjections = tag.getInteger("total_ejections_needed");
        stateUpdatingResumesAt = tag.getLong("state_updating_resumes_at");
        displayItem = tag.hasKey("display_item") ? new ItemStack(tag.getCompoundTag("display_item")) : ItemStack.EMPTY;
    }

    @Override
    public NBTTagCompound getUpdateTag() {
        NBTTagCompound tag = super.writeToNBT(new NBTTagCompound());
        tag.setInteger("vault_state", vaultState.ordinal());
        tag.setTag("display_item", displayItem.writeToNBT(new NBTTagCompound()));
        return tag;
    }

    @Override
    public void handleUpdateTag(NBTTagCompound tag) {
        vaultState = VaultState.byOrdinal(tag.getInteger("vault_state"));
        displayItem = tag.hasKey("display_item") ? new ItemStack(tag.getCompoundTag("display_item")) : ItemStack.EMPTY;
    }

    @Nullable
    @Override
    public SPacketUpdateTileEntity getUpdatePacket() {
        NBTTagCompound tag = new NBTTagCompound();
        tag.setInteger("vault_state", vaultState.ordinal());
        tag.setTag("display_item", displayItem.writeToNBT(new NBTTagCompound()));
        return new SPacketUpdateTileEntity(pos, 0, tag);
    }

    @Override
    public void onDataPacket(NetworkManager net, SPacketUpdateTileEntity pkt) {
        NBTTagCompound tag = pkt.getNbtCompound();
        VaultState prev = vaultState;
        vaultState = VaultState.byOrdinal(tag.getInteger("vault_state"));
        displayItem = tag.hasKey("display_item") ? new ItemStack(tag.getCompoundTag("display_item")) : ItemStack.EMPTY;
        if (world != null && prev != vaultState) {
            world.markBlockRangeForRenderUpdate(pos, pos);
            world.checkLight(pos);
        }
    }
}
