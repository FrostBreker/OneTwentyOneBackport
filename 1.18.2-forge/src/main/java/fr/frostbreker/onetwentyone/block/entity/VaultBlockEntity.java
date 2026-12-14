package fr.frostbreker.onetwentyone.block.entity;

import fr.frostbreker.onetwentyone.block.VaultBlock;
import fr.frostbreker.onetwentyone.init.ModBlockEntities;
import fr.frostbreker.onetwentyone.init.ModBlocks;
import fr.frostbreker.onetwentyone.init.ModEnchantments;
import fr.frostbreker.onetwentyone.init.ModItems;
import fr.frostbreker.onetwentyone.init.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import java.util.Random;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * BlockEntity for the 1.21 Vault: tracks per-player unlock UUIDs and ejects authentic Normal or Ominous Vault rewards.
 */
public class VaultBlockEntity extends BlockEntity {
    private final Set<UUID> rewardedPlayers = new HashSet<>();

    public VaultBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.VAULT.get(), pos, state);
    }

    public boolean tryUnlock(ServerLevel level, BlockState state, Player player, ItemStack held) {
        boolean ominous = state.getValue(VaultBlock.OMINOUS);
        boolean correctKey = ominous ? held.is(ModItems.OMINOUS_TRIAL_KEY.get()) : held.is(ModItems.TRIAL_KEY.get());
        if (!correctKey) {
            return false;
        }

        if (rewardedPlayers.contains(player.getUUID())) {
            player.displayClientMessage(new TranslatableComponent("message.onetwentyone.vault_already_unlocked"), true);
            level.playSound(null, worldPosition, ModSounds.VAULT_REJECT.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
            return false;
        }

        if (!player.getAbilities().instabuild) {
            held.shrink(1);
        }
        rewardedPlayers.add(player.getUUID());
        setChanged();

        Random random = level.random;
        int rolls = ominous ? 4 + random.nextInt(2) : 3 + random.nextInt(2);
        for (int i = 0; i < rolls; i++) {
            ejectItem(level, rollReward(random, ominous));
        }

        level.playSound(null, worldPosition, ModSounds.VAULT_OPEN.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
        level.playSound(null, worldPosition, ModSounds.VAULT_EJECT.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
        level.sendParticles(ominous ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.FLAME,
                worldPosition.getX() + 0.5, worldPosition.getY() + 1.1, worldPosition.getZ() + 0.5,
                20, 0.35, 0.35, 0.35, 0.08);
        return true;
    }

    private ItemStack rollReward(Random random, boolean ominous) {
        float roll = random.nextFloat();
        if (ominous) {
            if (roll < 0.12F) return new ItemStack(ModBlocks.HEAVY_CORE.get());
            if (roll < 0.24F) return new ItemStack(ModItems.FLOW_ARMOR_TRIM_SMITHING_TEMPLATE.get());
            if (roll < 0.36F) return EnchantedBookItem.createForEnchantment(new EnchantmentInstance(ModEnchantments.WIND_BURST.get(), 1));
            if (roll < 0.48F) return EnchantedBookItem.createForEnchantment(new EnchantmentInstance(ModEnchantments.BREACH.get(), 1 + random.nextInt(3)));
            if (roll < 0.60F) return EnchantedBookItem.createForEnchantment(new EnchantmentInstance(ModEnchantments.DENSITY.get(), 1 + random.nextInt(4)));
            if (roll < 0.72F) return new ItemStack(ModItems.MUSIC_DISC_CREATOR.get());
            if (roll < 0.84F) return new ItemStack(ModItems.WIND_CHARGE.get(), 8 + random.nextInt(8));
            if (roll < 0.92F) return new ItemStack(Items.DIAMOND, 2 + random.nextInt(3));
            return new ItemStack(Items.ENCHANTED_GOLDEN_APPLE);
        } else {
            if (roll < 0.14F) return new ItemStack(ModItems.BOLT_ARMOR_TRIM_SMITHING_TEMPLATE.get());
            if (roll < 0.26F) return new ItemStack(ModItems.WIND_CHARGE.get(), 4 + random.nextInt(8));
            if (roll < 0.38F) return new ItemStack(ModItems.BREEZE_ROD.get(), 1 + random.nextInt(2));
            if (roll < 0.48F) return new ItemStack(ModItems.FLOW_POTTERY_SHERD.get());
            if (roll < 0.58F) return new ItemStack(ModItems.GUSTER_POTTERY_SHERD.get());
            if (roll < 0.68F) return new ItemStack(ModItems.SCRAPE_POTTERY_SHERD.get());
            if (roll < 0.78F) return new ItemStack(ModItems.MUSIC_DISC_PRECIPICE.get());
            if (roll < 0.88F) return new ItemStack(Items.EMERALD, 3 + random.nextInt(5));
            return new ItemStack(Items.DIAMOND, 1 + random.nextInt(2));
        }
    }

    private void ejectItem(ServerLevel level, BlockPos pos, ItemStack stack) {
        ItemEntity entity = new ItemEntity(level, pos.getX() + 0.5, pos.getY() + 1.1, pos.getZ() + 0.5, stack);
        entity.setDeltaMovement((level.random.nextDouble() - 0.5) * 0.2, 0.35, (level.random.nextDouble() - 0.5) * 0.2);
        level.addFreshEntity(entity);
    }

    private void ejectItem(ServerLevel level, ItemStack stack) {
        ejectItem(level, worldPosition, stack);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        ListTag list = new ListTag();
        for (UUID id : rewardedPlayers) {
            list.add(StringTag.valueOf(id.toString()));
        }
        tag.put("rewarded_players", list);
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
    }
}
