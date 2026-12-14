package fr.frostbreker.onetwentyone.block.entity;

import fr.frostbreker.onetwentyone.block.VaultBlock;
import fr.frostbreker.onetwentyone.init.ModBlockEntities;
import fr.frostbreker.onetwentyone.init.ModBlocks;
import fr.frostbreker.onetwentyone.init.ModEnchantments;
import fr.frostbreker.onetwentyone.init.ModItems;
import fr.frostbreker.onetwentyone.init.ModSounds;
import net.minecraft.block.BlockState;
import net.minecraft.enchantment.EnchantmentData;
import net.minecraft.entity.item.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.EnchantedBookItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.nbt.ListNBT;
import net.minecraft.nbt.StringNBT;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.common.util.Constants;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;
import java.util.UUID;

public class VaultBlockEntity extends TileEntity {
    private final Set<UUID> rewardedPlayers = new HashSet<>();

    public VaultBlockEntity() {
        super(ModBlockEntities.VAULT.get());
    }

    public boolean tryUnlock(ServerWorld level, BlockState state, PlayerEntity player, ItemStack held) {
        boolean ominous = state.getValue(VaultBlock.OMINOUS);
        boolean correctKey = ominous ? held.getItem() == ModItems.OMINOUS_TRIAL_KEY.get() : held.getItem() == ModItems.TRIAL_KEY.get();
        if (!correctKey) return false;

        if (rewardedPlayers.contains(player.getUUID())) {
            player.displayClientMessage(new TranslationTextComponent("message.onetwentyone.vault_already_unlocked"), true);
            level.playSound(null, worldPosition, ModSounds.VAULT_REJECT.get(), SoundCategory.BLOCKS, 1.0F, 1.0F);
            return false;
        }

        if (!player.abilities.instabuild) held.shrink(1);
        rewardedPlayers.add(player.getUUID());
        setChanged();

        Random random = level.random;
        int rolls = ominous ? 4 + random.nextInt(2) : 3 + random.nextInt(2);
        for (int i = 0; i < rolls; i++) {
            ItemEntity entity = new ItemEntity(level, worldPosition.getX() + 0.5, worldPosition.getY() + 1.1, worldPosition.getZ() + 0.5, rollReward(random, ominous));
            entity.setDeltaMovement((random.nextDouble() - 0.5) * 0.2, 0.35, (random.nextDouble() - 0.5) * 0.2);
            level.addFreshEntity(entity);
        }

        level.playSound(null, worldPosition, ModSounds.VAULT_OPEN.get(), SoundCategory.BLOCKS, 1.0F, 1.0F);
        level.playSound(null, worldPosition, ModSounds.VAULT_EJECT.get(), SoundCategory.BLOCKS, 1.0F, 1.0F);
        level.sendParticles(ominous ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.FLAME,
                worldPosition.getX() + 0.5, worldPosition.getY() + 1.1, worldPosition.getZ() + 0.5, 20, 0.35, 0.35, 0.35, 0.08);
        return true;
    }

    private ItemStack rollReward(Random random, boolean ominous) {
        float roll = random.nextFloat();
        if (ominous) {
            if (roll < 0.12F) return new ItemStack(ModBlocks.HEAVY_CORE.get());
            if (roll < 0.24F) return new ItemStack(ModItems.FLOW_ARMOR_TRIM_SMITHING_TEMPLATE.get());
            if (roll < 0.36F) return EnchantedBookItem.createForEnchantment(new EnchantmentData(ModEnchantments.WIND_BURST.get(), 1));
            if (roll < 0.48F) return EnchantedBookItem.createForEnchantment(new EnchantmentData(ModEnchantments.BREACH.get(), 1 + random.nextInt(3)));
            if (roll < 0.60F) return EnchantedBookItem.createForEnchantment(new EnchantmentData(ModEnchantments.DENSITY.get(), 1 + random.nextInt(4)));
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

    @Override
    public CompoundNBT save(CompoundNBT tag) {
        super.save(tag);
        ListNBT list = new ListNBT();
        for (UUID id : rewardedPlayers) list.add(StringNBT.valueOf(id.toString()));
        tag.put("rewarded_players", list);
        return tag;
    }

    @Override
    public void load(BlockState state, CompoundNBT tag) {
        super.load(state, tag);
        rewardedPlayers.clear();
        ListNBT list = tag.getList("rewarded_players", Constants.NBT.TAG_STRING);
        for (int i = 0; i < list.size(); i++) {
            try { rewardedPlayers.add(UUID.fromString(list.getString(i))); } catch (IllegalArgumentException ignored) {}
        }
    }
}
