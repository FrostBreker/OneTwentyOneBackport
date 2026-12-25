package fr.frostbreker.onetwentyone.trial;

import fr.frostbreker.frostbackport.api.BackportCapabilities;
import fr.frostbreker.onetwentyone.init.ModItems;
import fr.frostbreker.onetwentyone.loot.Loot;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.WorldServer;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Loot of the trial spawners and vaults. Emeralds take the place of the items whose feature is switched off. */
public final class ChamberLoot {
    private ChamberLoot() {
    }

    public static List<ItemStack> roll(WorldServer level, ResourceLocation table) {
        return open(level, Loot.roll(table, new Loot.Context(level.rand)));
    }

    public static List<ItemStack> rollVault(WorldServer level, ResourceLocation table, @Nullable EntityPlayer player) {
        Loot.Context context = new Loot.Context(level.rand);
        if (player != null) {
            context.luck = player.getLuck();
            context.entity = player;
        }
        return open(level, Loot.roll(table, context));
    }

    /** All the trial spawners of a small area drop the same items on the players while they are ominous. */
    public static List<ItemStack> rollForArea(WorldServer level, ResourceLocation table, BlockPos pos) {
        BlockPos area = new BlockPos(MathHelper.floor(pos.getX() / 30.0F), MathHelper.floor(pos.getY() / 20.0F), MathHelper.floor(pos.getZ() / 30.0F));
        return open(level, Loot.roll(table, new Loot.Context(new Random(level.getSeed() + area.toLong()))));
    }

    /** Puts on a mob what the table gives. It never drops it. */
    public static void equip(WorldServer level, EntityLiving mob, ResourceLocation table, float dropChance) {
        for (ItemStack stack : roll(level, table)) {
            EntityEquipmentSlot slot = EntityLiving.getSlotForItemStack(stack);
            mob.setItemStackToSlot(slot, stack);
            mob.setDropChance(slot, dropChance);
        }
    }

    private static List<ItemStack> open(WorldServer level, List<ItemStack> items) {
        List<ItemStack> open = new ArrayList<>();
        for (ItemStack stack : items) {
            if (!stack.isEmpty()) {
                String feature = feature(stack.getItem());
                open.add(feature == null || BackportCapabilities.isFeatureEnabled(feature) ? stack : new ItemStack(Items.EMERALD, 2 + level.rand.nextInt(4)));
            }
        }
        return open;
    }

    @Nullable
    private static String feature(Item item) {
        if (item == ModItems.MUSIC_DISC_CREATOR.get() || item == ModItems.MUSIC_DISC_PRECIPICE.get()) {
            return "onetwentyone:music_discs";
        }
        if (item == ModItems.FLOW_ARMOR_TRIM_SMITHING_TEMPLATE.get() || item == ModItems.BOLT_ARMOR_TRIM_SMITHING_TEMPLATE.get()) {
            return "onetwentyone:trims";
        }
        return null;
    }
}
