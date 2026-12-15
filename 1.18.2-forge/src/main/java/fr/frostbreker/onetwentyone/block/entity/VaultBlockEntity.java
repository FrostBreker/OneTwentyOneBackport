package fr.frostbreker.onetwentyone.block.entity;

import fr.frostbreker.onetwentyone.block.VaultBlock;
import fr.frostbreker.onetwentyone.block.VaultState;
import fr.frostbreker.onetwentyone.init.ModBlockEntities;
import fr.frostbreker.onetwentyone.init.ModItems;
import fr.frostbreker.onetwentyone.init.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Vanilla 1.21 vault logic ({@code VaultBlockEntity.Server}): activates when an unrewarded player is within 4 blocks,
 * unlocks with the matching key (14 ticks), then ejects the rolled loot one item every 20 ticks.
 */
public class VaultBlockEntity extends BlockEntity {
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

    public VaultBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.VAULT.get(), pos, state);
    }

    public ItemStack getDisplayItem() {
        return displayItem;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, VaultBlockEntity vault) {
        ServerLevel server = (ServerLevel) level;
        long now = level.getGameTime();
        VaultState current = state.getValue(VaultBlock.STATE);
        boolean ominous = state.getValue(VaultBlock.OMINOUS);

        if (current != VaultState.INACTIVE && now >= vault.nextDisplayCycle) {
            vault.nextDisplayCycle = now + DISPLAY_CYCLE;
            if (current == VaultState.ACTIVE) {
                vault.setDisplay(VaultRewards.displayItem(level.random, ominous));
            }
        }

        if (now < vault.stateUpdatingResumesAt) {
            return;
        }
        VaultState next = current;
        switch (current) {
            case INACTIVE:
                next = vault.hasNearbyUnrewardedPlayer(server, ACTIVATION_RANGE) ? VaultState.ACTIVE : VaultState.INACTIVE;
                vault.stateUpdatingResumesAt = now + UPDATE_RATE;
                break;
            case ACTIVE:
                next = vault.hasNearbyUnrewardedPlayer(server, DEACTIVATION_RANGE) ? VaultState.ACTIVE : VaultState.INACTIVE;
                vault.stateUpdatingResumesAt = now + UPDATE_RATE;
                break;
            case UNLOCKING:
                next = VaultState.EJECTING;
                vault.stateUpdatingResumesAt = now + EJECT_DELAY;
                break;
            case EJECTING:
                if (vault.itemsToEject.isEmpty()) {
                    vault.setDisplay(ItemStack.EMPTY);
                    next = vault.hasNearbyUnrewardedPlayer(server, DEACTIVATION_RANGE) ? VaultState.ACTIVE : VaultState.INACTIVE;
                    vault.stateUpdatingResumesAt = now + UPDATE_RATE;
                } else {
                    float progress = 1.0F - (vault.itemsToEject.size() - 1) / (float) Math.max(1, vault.totalEjections);
                    ItemStack item = vault.itemsToEject.remove(0);
                    vault.setDisplay(item);
                    vault.eject(server, pos, state, item, progress);
                    vault.stateUpdatingResumesAt = now + EJECT_DELAY;
                    vault.setChanged();
                }
                break;
            default:
                break;
        }
        if (next != current) {
            vault.onTransition(server, pos, state, current, next);
            level.setBlock(pos, state.setValue(VaultBlock.STATE, next), 3);
        }
    }

    private void onTransition(ServerLevel level, BlockPos pos, BlockState state, VaultState from, VaultState to) {
        boolean ominous = state.getValue(VaultBlock.OMINOUS);
        if (from == VaultState.INACTIVE && to == VaultState.ACTIVE) {
            level.playSound(null, pos, ModSounds.VAULT_ACTIVATE.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
            level.sendParticles(ominous ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.SMALL_FLAME,
                    pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, 20, 0.3D, 0.3D, 0.3D, 0.0D);
        } else if (to == VaultState.INACTIVE) {
            level.playSound(null, pos, ModSounds.VAULT_DEACTIVATE.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
            level.sendParticles(ParticleTypes.SMOKE, pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, 20, 0.3D, 0.3D, 0.3D, 0.0D);
            setDisplay(ItemStack.EMPTY);
        } else if (to == VaultState.EJECTING) {
            level.playSound(null, pos, ModSounds.VAULT_OPEN.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
        } else if (from == VaultState.EJECTING) {
            level.playSound(null, pos, ModSounds.VAULT_CLOSE_SHUTTER.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
        }
    }

    private boolean hasNearbyUnrewardedPlayer(ServerLevel level, double range) {
        Vec3 center = Vec3.atCenterOf(worldPosition);
        for (Player p : level.players()) {
            if (!p.isSpectator() && p.isAlive() && p.position().closerThan(center, range) && !rewardedPlayers.contains(p.getUUID())) {
                return true;
            }
        }
        return false;
    }

    /** Vanilla {@code tryInsertKey}. Returns true when the key was consumed. */
    public boolean tryInsertKey(ServerLevel level, BlockState state, Player player, ItemStack held) {
        if (state.getValue(VaultBlock.STATE) != VaultState.ACTIVE || held.isEmpty()) {
            return false;
        }
        boolean ominous = state.getValue(VaultBlock.OMINOUS);
        boolean correctKey = ominous ? held.is(ModItems.OMINOUS_TRIAL_KEY.get()) : held.is(ModItems.TRIAL_KEY.get());
        if (!correctKey) {
            level.playSound(null, worldPosition, ModSounds.VAULT_INSERT_ITEM_FAIL.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
            return false;
        }
        if (rewardedPlayers.contains(player.getUUID())) {
            level.playSound(null, worldPosition, ModSounds.VAULT_REJECT.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
            return false;
        }
        List<ItemStack> loot = VaultRewards.roll(level.random, ominous);
        if (loot.isEmpty()) {
            level.playSound(null, worldPosition, ModSounds.VAULT_INSERT_ITEM_FAIL.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
            return false;
        }
        if (!player.getAbilities().instabuild) {
            held.shrink(1);
        }
        rewardedPlayers.add(player.getUUID());
        itemsToEject.clear();
        itemsToEject.addAll(loot);
        totalEjections = loot.size();
        stateUpdatingResumesAt = level.getGameTime() + UNLOCKING_DELAY;
        level.playSound(null, worldPosition, ModSounds.VAULT_INSERT_ITEM.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
        level.setBlock(worldPosition, state.setValue(VaultBlock.STATE, VaultState.UNLOCKING), 3);
        setChanged();
        return true;
    }

    private void eject(ServerLevel level, BlockPos pos, BlockState state, ItemStack stack, float progress) {
        Direction facing = state.getValue(VaultBlock.FACING);
        Vec3 out = Vec3.atCenterOf(pos).add(facing.getStepX() * 0.7D, 0.0D, facing.getStepZ() * 0.7D);
        ItemEntity entity = new ItemEntity(level, out.x, out.y - 0.2D, out.z, stack.copy());
        entity.setDeltaMovement(facing.getStepX() * 0.1D + (level.random.nextDouble() - 0.5D) * 0.05D, 0.1D,
                facing.getStepZ() * 0.1D + (level.random.nextDouble() - 0.5D) * 0.05D);
        level.addFreshEntity(entity);
        level.playSound(null, pos, ModSounds.VAULT_EJECT.get(), SoundSource.BLOCKS, 1.0F, 0.8F + 0.4F * progress);
        level.sendParticles(ParticleTypes.SMALL_FLAME, out.x, out.y, out.z, 6, 0.1D, 0.1D, 0.1D, 0.0D);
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
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        ListTag list = new ListTag();
        for (UUID id : rewardedPlayers) {
            list.add(StringTag.valueOf(id.toString()));
        }
        tag.put("rewarded_players", list);
        ListTag eject = new ListTag();
        for (ItemStack s : itemsToEject) {
            eject.add(s.save(new CompoundTag()));
        }
        tag.put("items_to_eject", eject);
        tag.putInt("total_ejections_needed", totalEjections);
        tag.putLong("state_updating_resumes_at", stateUpdatingResumesAt);
        tag.put("display_item", displayItem.save(new CompoundTag()));
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        rewardedPlayers.clear();
        ListTag list = tag.getList("rewarded_players", Tag.TAG_STRING);
        for (int i = 0; i < list.size(); i++) {
            try {
                rewardedPlayers.add(UUID.fromString(list.getString(i)));
            } catch (IllegalArgumentException ignored) {
            }
        }
        itemsToEject.clear();
        ListTag eject = tag.getList("items_to_eject", Tag.TAG_COMPOUND);
        for (int i = 0; i < eject.size(); i++) {
            itemsToEject.add(ItemStack.of(eject.getCompound(i)));
        }
        totalEjections = tag.getInt("total_ejections_needed");
        stateUpdatingResumesAt = tag.getLong("state_updating_resumes_at");
        displayItem = ItemStack.of(tag.getCompound("display_item"));
    }

    /** Only the display item goes to clients (vanilla shared data). */
    @Override
    public CompoundTag getUpdateTag() {
        CompoundTag tag = new CompoundTag();
        tag.put("display_item", displayItem.save(new CompoundTag()));
        return tag;
    }

    @Override
    public void handleUpdateTag(CompoundTag tag) {
        displayItem = ItemStack.of(tag.getCompound("display_item"));
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void onDataPacket(net.minecraft.network.Connection net, ClientboundBlockEntityDataPacket pkt) {
        if (pkt.getTag() != null) {
            handleUpdateTag(pkt.getTag());
        }
    }
}
