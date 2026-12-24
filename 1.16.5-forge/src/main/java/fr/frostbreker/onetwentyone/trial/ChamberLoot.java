package fr.frostbreker.onetwentyone.trial;

import fr.frostbreker.frostbackport.api.BackportCapabilities;
import fr.frostbreker.onetwentyone.init.ModItems;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.loot.LootContext;
import net.minecraft.loot.LootParameterSets;
import net.minecraft.loot.LootParameters;
import net.minecraft.loot.LootTable;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.server.ServerWorld;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

/** Loot of the trial spawners and vaults. Emeralds take the place of the items whose feature is switched off. */
public final class ChamberLoot {
    private ChamberLoot() {
    }

    private static LootTable table(ServerWorld level, ResourceLocation name) {
        return level.getServer().getLootTables().get(name);
    }

    public static List<ItemStack> roll(ServerWorld level, ResourceLocation table) {
        return open(level, table(level, table).getRandomItems(new LootContext.Builder(level).create(LootParameterSets.EMPTY)));
    }

    public static List<ItemStack> rollVault(ServerWorld level, ResourceLocation table, BlockPos vault, @Nullable PlayerEntity player) {
        LootContext.Builder params = new LootContext.Builder(level).withParameter(LootParameters.ORIGIN, Vector3d.atCenterOf(vault));
        if (player != null) {
            params.withLuck(player.getLuck()).withParameter(LootParameters.THIS_ENTITY, player);
        }
        return open(level, table(level, table).getRandomItems(params.create(LootParameterSets.CHEST)));
    }

    /** All the trial spawners of a small area drop the same items on the players while they are ominous. */
    public static List<ItemStack> rollForArea(ServerWorld level, ResourceLocation table, BlockPos pos) {
        BlockPos area = new BlockPos(MathHelper.floor(pos.getX() / 30.0F), MathHelper.floor(pos.getY() / 20.0F), MathHelper.floor(pos.getZ() / 30.0F));
        return open(level, table(level, table).getRandomItems(new LootContext.Builder(level)
                .withOptionalRandomSeed(level.getSeed() + area.asLong()).create(LootParameterSets.EMPTY)));
    }

    /** Puts on a mob what the table gives. It never drops it. */
    public static void equip(ServerWorld level, MobEntity mob, ResourceLocation table, float dropChance) {
        for (ItemStack stack : roll(level, table)) {
            EquipmentSlotType slot = MobEntity.getEquipmentSlotForItem(stack);
            mob.setItemSlot(slot, stack);
            mob.setDropChance(slot, dropChance);
        }
    }

    private static List<ItemStack> open(ServerWorld level, List<ItemStack> items) {
        List<ItemStack> open = new ArrayList<>();
        for (ItemStack stack : items) {
            if (!stack.isEmpty()) {
                String feature = feature(stack.getItem());
                open.add(feature == null || BackportCapabilities.isFeatureEnabled(feature) ? stack : new ItemStack(Items.EMERALD, 2 + level.random.nextInt(4)));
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
