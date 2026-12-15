package fr.frostbreker.onetwentyone.block.entity;

import fr.frostbreker.onetwentyone.block.VaultBlock;
import fr.frostbreker.onetwentyone.block.VaultState;
import fr.frostbreker.onetwentyone.init.ModBlockEntities;
import fr.frostbreker.onetwentyone.init.ModItems;
import fr.frostbreker.onetwentyone.init.ModSounds;
import net.minecraft.block.BlockState;
import net.minecraft.entity.item.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.nbt.ListNBT;
import net.minecraft.nbt.StringNBT;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.play.server.SUpdateTileEntityPacket;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.tileentity.ITickableTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.Direction;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.server.ServerWorld;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Vanilla 1.21 vault logic ({@code VaultBlockEntity.Server}): activates when an unrewarded player is within 4 blocks,
 * unlocks with the matching key (14 ticks), then ejects the rolled loot one item every 20 ticks.
 */
public class VaultBlockEntity extends TileEntity implements ITickableTileEntity {
    private static final double ACTIVATION_RANGE = 4.0D;
    private static final double DEACTIVATION_RANGE = 4.5D;
    private static final int UPDATE_RATE = 20;
    private static final int UNLOCKING_DELAY = 14;
    private static final int EJECT_DELAY = 20;
    private static final int DISPLAY_CYCLE = 20;

    private final Set<UUID> rewardedPlayers = new HashSet<>();
    private final List<ItemStack> itemsToEject = new ArrayList<>();
    private int totalEjections;
    private long stateUpdatingResumesAt;
    private ItemStack displayItem = ItemStack.EMPTY;
    private long nextDisplayCycle;

    public VaultBlockEntity() {
        super(ModBlockEntities.VAULT.get());
    }

    public ItemStack getDisplayItem() {
        return displayItem;
    }

    @Override
    public void tick() {
        if (level == null || level.isClientSide) return;
        ServerWorld server = (ServerWorld) level;
        BlockPos pos = worldPosition;
        BlockState state = getBlockState();
        if (!state.hasProperty(VaultBlock.STATE)) return;
        long now = level.getGameTime();
        VaultState current = state.getValue(VaultBlock.STATE);
        boolean ominous = state.getValue(VaultBlock.OMINOUS);

        if (current != VaultState.INACTIVE && now >= nextDisplayCycle) {
            nextDisplayCycle = now + DISPLAY_CYCLE;
            if (current == VaultState.ACTIVE) {
                setDisplay(VaultRewards.displayItem(level.random, ominous));
            }
        }

        if (now < stateUpdatingResumesAt) {
            return;
        }
        VaultState next = current;
        switch (current) {
            case INACTIVE:
                next = hasNearbyUnrewardedPlayer(server, ACTIVATION_RANGE) ? VaultState.ACTIVE : VaultState.INACTIVE;
                stateUpdatingResumesAt = now + UPDATE_RATE;
                break;
            case ACTIVE:
                next = hasNearbyUnrewardedPlayer(server, DEACTIVATION_RANGE) ? VaultState.ACTIVE : VaultState.INACTIVE;
                stateUpdatingResumesAt = now + UPDATE_RATE;
                break;
            case UNLOCKING:
                next = VaultState.EJECTING;
                stateUpdatingResumesAt = now + EJECT_DELAY;
                break;
            case EJECTING:
                if (itemsToEject.isEmpty()) {
                    setDisplay(ItemStack.EMPTY);
                    next = hasNearbyUnrewardedPlayer(server, DEACTIVATION_RANGE) ? VaultState.ACTIVE : VaultState.INACTIVE;
                    stateUpdatingResumesAt = now + UPDATE_RATE;
                } else {
                    float progress = 1.0F - (itemsToEject.size() - 1) / (float) Math.max(1, totalEjections);
                    ItemStack item = itemsToEject.remove(0);
                    setDisplay(item);
                    eject(server, pos, state, item, progress);
                    stateUpdatingResumesAt = now + EJECT_DELAY;
                    setChanged();
                }
                break;
            default:
                break;
        }
        if (next != current) {
            onTransition(server, pos, state, current, next);
            level.setBlock(pos, state.setValue(VaultBlock.STATE, next), 3);
        }
    }

    private void onTransition(ServerWorld level, BlockPos pos, BlockState state, VaultState from, VaultState to) {
        boolean ominous = state.getValue(VaultBlock.OMINOUS);
        if (from == VaultState.INACTIVE && to == VaultState.ACTIVE) {
            level.playSound(null, pos, ModSounds.VAULT_ACTIVATE.get(), SoundCategory.BLOCKS, 1.0F, 1.0F);
            level.sendParticles(ominous ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.FLAME,
                    pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, 20, 0.3D, 0.3D, 0.3D, 0.0D);
        } else if (to == VaultState.INACTIVE) {
            level.playSound(null, pos, ModSounds.VAULT_DEACTIVATE.get(), SoundCategory.BLOCKS, 1.0F, 1.0F);
            level.sendParticles(ParticleTypes.SMOKE, pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, 20, 0.3D, 0.3D, 0.3D, 0.0D);
            setDisplay(ItemStack.EMPTY);
        } else if (to == VaultState.EJECTING) {
            level.playSound(null, pos, ModSounds.VAULT_OPEN.get(), SoundCategory.BLOCKS, 1.0F, 1.0F);
        } else if (from == VaultState.EJECTING) {
            level.playSound(null, pos, ModSounds.VAULT_CLOSE_SHUTTER.get(), SoundCategory.BLOCKS, 1.0F, 1.0F);
        }
    }

    private boolean hasNearbyUnrewardedPlayer(ServerWorld level, double range) {
        Vector3d center = Vector3d.atCenterOf(worldPosition);
        for (PlayerEntity p : level.players()) {
            if (!p.isSpectator() && p.isAlive() && p.position().closerThan(center, range) && !rewardedPlayers.contains(p.getUUID())) {
                return true;
            }
        }
        return false;
    }

    /** Vanilla {@code tryInsertKey}. Returns true when the key was consumed. */
    public boolean tryInsertKey(ServerWorld level, BlockState state, PlayerEntity player, ItemStack held) {
        if (state.getValue(VaultBlock.STATE) != VaultState.ACTIVE || held.isEmpty()) {
            return false;
        }
        boolean ominous = state.getValue(VaultBlock.OMINOUS);
        boolean correctKey = ominous ? held.getItem() == ModItems.OMINOUS_TRIAL_KEY.get() : held.getItem() == ModItems.TRIAL_KEY.get();
        if (!correctKey) {
            level.playSound(null, worldPosition, ModSounds.VAULT_INSERT_ITEM_FAIL.get(), SoundCategory.BLOCKS, 1.0F, 1.0F);
            return false;
        }
        if (rewardedPlayers.contains(player.getUUID())) {
            level.playSound(null, worldPosition, ModSounds.VAULT_REJECT.get(), SoundCategory.BLOCKS, 1.0F, 1.0F);
            return false;
        }
        List<ItemStack> loot = VaultRewards.roll(level.random, ominous);
        if (loot.isEmpty()) {
            level.playSound(null, worldPosition, ModSounds.VAULT_INSERT_ITEM_FAIL.get(), SoundCategory.BLOCKS, 1.0F, 1.0F);
            return false;
        }
        if (!player.abilities.instabuild) {
            held.shrink(1);
        }
        rewardedPlayers.add(player.getUUID());
        itemsToEject.clear();
        itemsToEject.addAll(loot);
        totalEjections = loot.size();
        stateUpdatingResumesAt = level.getGameTime() + UNLOCKING_DELAY;
        level.playSound(null, worldPosition, ModSounds.VAULT_INSERT_ITEM.get(), SoundCategory.BLOCKS, 1.0F, 1.0F);
        level.setBlock(worldPosition, state.setValue(VaultBlock.STATE, VaultState.UNLOCKING), 3);
        setChanged();
        return true;
    }

    private void eject(ServerWorld level, BlockPos pos, BlockState state, ItemStack stack, float progress) {
        Direction facing = state.getValue(VaultBlock.FACING);
        Vector3d out = Vector3d.atCenterOf(pos).add(facing.getStepX() * 0.7D, 0.0D, facing.getStepZ() * 0.7D);
        ItemEntity entity = new ItemEntity(level, out.x, out.y - 0.2D, out.z, stack.copy());
        entity.setDeltaMovement(facing.getStepX() * 0.1D + (level.random.nextDouble() - 0.5D) * 0.05D, 0.1D,
                facing.getStepZ() * 0.1D + (level.random.nextDouble() - 0.5D) * 0.05D);
        level.addFreshEntity(entity);
        level.playSound(null, pos, ModSounds.VAULT_EJECT.get(), SoundCategory.BLOCKS, 1.0F, 0.8F + 0.4F * progress);
        level.sendParticles(ParticleTypes.FLAME, out.x, out.y, out.z, 6, 0.1D, 0.1D, 0.1D, 0.0D);
    }

    private void setDisplay(ItemStack stack) {
        if (!ItemStack.matches(displayItem, stack)) {
            displayItem = stack.copy();
            setChanged();
            if (level != null) {
                level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
            }
        }
    }

    @Override
    public CompoundNBT save(CompoundNBT tag) {
        super.save(tag);
        ListNBT list = new ListNBT();
        for (UUID id : rewardedPlayers) {
            list.add(StringNBT.valueOf(id.toString()));
        }
        tag.put("rewarded_players", list);
        ListNBT eject = new ListNBT();
        for (ItemStack s : itemsToEject) {
            eject.add(s.save(new CompoundNBT()));
        }
        tag.put("items_to_eject", eject);
        tag.putInt("total_ejections_needed", totalEjections);
        tag.putLong("state_updating_resumes_at", stateUpdatingResumesAt);
        tag.put("display_item", displayItem.save(new CompoundNBT()));
        return tag;
    }

    @Override
    public void load(BlockState state, CompoundNBT tag) {
        super.load(state, tag);
        rewardedPlayers.clear();
        ListNBT list = tag.getList("rewarded_players", 8);
        for (int i = 0; i < list.size(); i++) {
            try {
                rewardedPlayers.add(UUID.fromString(list.getString(i)));
            } catch (IllegalArgumentException ignored) {
            }
        }
        itemsToEject.clear();
        ListNBT eject = tag.getList("items_to_eject", 10);
        for (int i = 0; i < eject.size(); i++) {
            itemsToEject.add(ItemStack.of(eject.getCompound(i)));
        }
        totalEjections = tag.getInt("total_ejections_needed");
        stateUpdatingResumesAt = tag.getLong("state_updating_resumes_at");
        displayItem = ItemStack.of(tag.getCompound("display_item"));
    }

    /** Only the display item goes to clients (vanilla shared data). */
    @Override
    public CompoundNBT getUpdateTag() {
        CompoundNBT tag = super.save(new CompoundNBT());
        tag.put("display_item", displayItem.save(new CompoundNBT()));
        return tag;
    }

    @Override
    public void handleUpdateTag(BlockState state, CompoundNBT tag) {
        displayItem = ItemStack.of(tag.getCompound("display_item"));
    }

    @Override
    public SUpdateTileEntityPacket getUpdatePacket() {
        CompoundNBT tag = new CompoundNBT();
        tag.put("display_item", displayItem.save(new CompoundNBT()));
        return new SUpdateTileEntityPacket(worldPosition, 0, tag);
    }

    @Override
    public void onDataPacket(NetworkManager net, SUpdateTileEntityPacket pkt) {
        displayItem = ItemStack.of(pkt.getTag().getCompound("display_item"));
    }
}
