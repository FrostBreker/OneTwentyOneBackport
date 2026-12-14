package fr.frostbreker.onetwentyone.block.tile;

import fr.frostbreker.onetwentyone.block.BlockVault;
import fr.frostbreker.onetwentyone.init.ModBlocks;
import fr.frostbreker.onetwentyone.init.ModEnchantments;
import fr.frostbreker.onetwentyone.init.ModItems;
import fr.frostbreker.onetwentyone.init.ModSounds;
import net.minecraft.block.state.IBlockState;
import net.minecraft.enchantment.EnchantmentData;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemEnchantedBook;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.World;
import net.minecraftforge.common.util.Constants;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;
import java.util.UUID;

public class TileEntityVault extends TileEntity {
    private final Set<UUID> rewardedPlayers = new HashSet<>();

    public boolean tryUnlock(World world, IBlockState state, EntityPlayer player, ItemStack held) {
        boolean ominous = state.getValue(BlockVault.OMINOUS);
        boolean correctKey = ominous ? held.getItem() == ModItems.OMINOUS_TRIAL_KEY : held.getItem() == ModItems.TRIAL_KEY;
        if (!correctKey) return false;

        if (rewardedPlayers.contains(player.getUniqueID())) {
            player.sendStatusMessage(new TextComponentTranslation("message.onetwentyone.vault_already_unlocked"), true);
            world.playSound(null, pos, ModSounds.VAULT_REJECT, SoundCategory.BLOCKS, 1.0F, 1.0F);
            return false;
        }

        if (!player.capabilities.isCreativeMode) held.shrink(1);
        rewardedPlayers.add(player.getUniqueID());
        markDirty();

        Random r = world.rand;
        int rolls = ominous ? 4 + r.nextInt(2) : 3 + r.nextInt(2);
        for (int i = 0; i < rolls; i++) {
            EntityItem ei = new EntityItem(world, pos.getX() + 0.5, pos.getY() + 1.1, pos.getZ() + 0.5, rollReward(r, ominous));
            ei.motionX = (r.nextDouble() - 0.5) * 0.2;
            ei.motionY = 0.35;
            ei.motionZ = (r.nextDouble() - 0.5) * 0.2;
            world.spawnEntity(ei);
        }
        world.playSound(null, pos, ModSounds.VAULT_OPEN, SoundCategory.BLOCKS, 1.0F, 1.0F);
        world.playSound(null, pos, ModSounds.VAULT_EJECT, SoundCategory.BLOCKS, 1.0F, 1.0F);
        return true;
    }

    private ItemStack rollReward(Random r, boolean ominous) {
        float f = r.nextFloat();
        if (ominous) {
            if (f < 0.12F) return new ItemStack(ModBlocks.HEAVY_CORE);
            if (f < 0.24F) return new ItemStack(ModItems.FLOW_TRIM_TEMPLATE);
            if (f < 0.36F) return ItemEnchantedBook.getEnchantedItemStack(new EnchantmentData(ModEnchantments.WIND_BURST, 1));
            if (f < 0.48F) return ItemEnchantedBook.getEnchantedItemStack(new EnchantmentData(ModEnchantments.BREACH, 1 + r.nextInt(3)));
            if (f < 0.60F) return ItemEnchantedBook.getEnchantedItemStack(new EnchantmentData(ModEnchantments.DENSITY, 1 + r.nextInt(4)));
            if (f < 0.72F) return new ItemStack(ModItems.MUSIC_DISC_CREATOR);
            if (f < 0.84F) return new ItemStack(ModItems.WIND_CHARGE, 8 + r.nextInt(8));
            if (f < 0.92F) return new ItemStack(Items.DIAMOND, 2 + r.nextInt(3));
            return new ItemStack(Items.GOLDEN_APPLE, 1, 1);
        } else {
            if (f < 0.14F) return new ItemStack(ModItems.BOLT_TRIM_TEMPLATE);
            if (f < 0.26F) return new ItemStack(ModItems.WIND_CHARGE, 4 + r.nextInt(8));
            if (f < 0.38F) return new ItemStack(ModItems.BREEZE_ROD, 1 + r.nextInt(2));
            if (f < 0.48F) return new ItemStack(ModItems.FLOW_POTTERY_SHERD);
            if (f < 0.58F) return new ItemStack(ModItems.GUSTER_POTTERY_SHERD);
            if (f < 0.68F) return new ItemStack(ModItems.SCRAPE_POTTERY_SHERD);
            if (f < 0.78F) return new ItemStack(ModItems.MUSIC_DISC_PRECIPICE);
            if (f < 0.88F) return new ItemStack(Items.EMERALD, 3 + r.nextInt(5));
            return new ItemStack(Items.DIAMOND, 1 + r.nextInt(2));
        }
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        NBTTagList list = new NBTTagList();
        for (UUID id : rewardedPlayers) list.appendTag(new NBTTagString(id.toString()));
        tag.setTag("rewarded_players", list);
        return tag;
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        rewardedPlayers.clear();
        NBTTagList list = tag.getTagList("rewarded_players", Constants.NBT.TAG_STRING);
        for (int i = 0; i < list.tagCount(); i++) {
            try { rewardedPlayers.add(UUID.fromString(list.getStringTagAt(i))); } catch (IllegalArgumentException ignored) {}
        }
    }
}
