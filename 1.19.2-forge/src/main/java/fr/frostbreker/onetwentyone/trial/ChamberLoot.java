package fr.frostbreker.onetwentyone.trial;

import fr.frostbreker.frostbackport.api.BackportCapabilities;
import fr.frostbreker.onetwentyone.init.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

/** Loot of the trial spawners and vaults. Emeralds take the place of the items whose feature is switched off. */
public final class ChamberLoot {
    private ChamberLoot() {
    }

    private static LootTable table(ServerLevel level, ResourceLocation name) {
        return level.getServer().getLootTables().get(name);
    }

    public static List<ItemStack> roll(ServerLevel level, ResourceLocation table) {
        return open(level, table(level, table).getRandomItems(new LootContext.Builder(level).create(LootContextParamSets.EMPTY)));
    }

    public static List<ItemStack> rollVault(ServerLevel level, ResourceLocation table, BlockPos vault, @Nullable Player player) {
        LootContext.Builder params = new LootContext.Builder(level).withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(vault));
        if (player != null) {
            params.withLuck(player.getLuck()).withParameter(LootContextParams.THIS_ENTITY, player);
        }
        return open(level, table(level, table).getRandomItems(params.create(LootContextParamSets.CHEST)));
    }

    /** All the trial spawners of a small area drop the same items on the players while they are ominous. */
    public static List<ItemStack> rollForArea(ServerLevel level, ResourceLocation table, BlockPos pos) {
        BlockPos area = new BlockPos(Mth.floor(pos.getX() / 30.0F), Mth.floor(pos.getY() / 20.0F), Mth.floor(pos.getZ() / 30.0F));
        return open(level, table(level, table).getRandomItems(new LootContext.Builder(level)
                .withOptionalRandomSeed(level.getSeed() + area.asLong()).create(LootContextParamSets.EMPTY)));
    }

    /** Puts on a mob what the table gives. It never drops it. */
    public static void equip(ServerLevel level, Mob mob, ResourceLocation table, float dropChance) {
        for (ItemStack stack : roll(level, table)) {
            EquipmentSlot slot = Mob.getEquipmentSlotForItem(stack);
            mob.setItemSlot(slot, stack);
            mob.setDropChance(slot, dropChance);
        }
    }

    private static List<ItemStack> open(ServerLevel level, List<ItemStack> items) {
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
