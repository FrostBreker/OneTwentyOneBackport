package fr.frostbreker.onetwentyone.map;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.init.ModStructures;
import net.minecraft.entity.Entity;
import net.minecraft.entity.merchant.villager.VillagerTrades;
import net.minecraft.item.FilledMapItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.MerchantOffer;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.nbt.ListNBT;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.gen.feature.structure.Structure;
import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.storage.MapDecoration;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.Locale;
import java.util.Random;
import java.util.function.Supplier;

/**
 * The maps to structures that 1.16.5 does not know. The kinds of marks of 1.16.5 are a closed list, so that a mark
 * of the mod is a red cross with a turn of its own.
 */
public enum ExplorerMaps {
    VILLAGE_DESERT(1, "desert_village", ExplorerMaps.GRAY, () -> Structure.VILLAGE, "desert"),
    VILLAGE_PLAINS(2, "plains_village", ExplorerMaps.GRAY, () -> Structure.VILLAGE, "plains"),
    VILLAGE_SAVANNA(3, "savanna_village", ExplorerMaps.GRAY, () -> Structure.VILLAGE, "savanna"),
    TRIAL_CHAMBERS(4, "trial_chambers", 0xC26B4C, ModStructures.TRIAL_CHAMBER, null),
    VILLAGE_SNOWY(5, "snowy_village", ExplorerMaps.GRAY, () -> Structure.VILLAGE, "snowy_tundra"),
    VILLAGE_TAIGA(6, "taiga_village", ExplorerMaps.GRAY, () -> Structure.VILLAGE, "taiga"),
    EXPLORER_JUNGLE(7, "jungle_temple", ExplorerMaps.GRAY, () -> Structure.JUNGLE_TEMPLE, null),
    EXPLORER_SWAMP(9, "swamp_hut", ExplorerMaps.GRAY, () -> Structure.SWAMP_HUT, null);

    private static final int GRAY = 0x999999;
    private static final int SEARCH_RADIUS = 100;
    private final int turn;
    private final int color;
    private final ResourceLocation texture;
    private final Supplier<? extends Structure<?>> structure;
    private final String biome;

    ExplorerMaps(int turn, String texture, int color, Supplier<? extends Structure<?>> structure, String biome) {
        this.turn = turn;
        this.color = color;
        this.texture = OneTwentyOneMod.id("textures/map/" + texture + ".png");
        this.structure = structure;
        this.biome = biome;
    }

    private String id() {
        return this.name().toLowerCase(Locale.ROOT);
    }

    /** The kind of map that such a mark belongs to, null for the marks of the game. */
    public static ExplorerMaps byMark(MapDecoration mark) {
        if (mark.getType() == MapDecoration.Type.RED_X) {
            for (ExplorerMaps map : values()) {
                if (map.turn == mark.getRot()) {
                    return map;
                }
            }
        }
        return null;
    }

    public ResourceLocation texture() {
        return this.texture;
    }

    public VillagerTrades.ITrade trade(int emeralds, int experience) {
        return (trader, random) -> this.offer(trader, random, emeralds, experience);
    }

    private MerchantOffer offer(Entity trader, Random random, int emeralds, int experience) {
        if (!(trader.level instanceof ServerWorld level)) {
            return null;
        }
        BlockPos place = this.find(level, trader.blockPosition());
        return place == null ? null : new MerchantOffer(new ItemStack(Items.EMERALD, emeralds), new ItemStack(Items.COMPASS), this.create(level, place), 12, experience, 0.2F);
    }

    @Nullable
    public BlockPos find(ServerWorld level, BlockPos from) {
        return this.biome == null ? level.findNearestMapFeature(this.structure.get(), from, SEARCH_RADIUS, true)
                : StructureFinder.findNew(level, this.structure.get(), Collections.singleton(new ResourceLocation(this.biome)), from, SEARCH_RADIUS);
    }

    public ItemStack create(ServerWorld level, BlockPos place) {
        ItemStack map = FilledMapItem.create(level, place.getX(), place.getZ(), (byte) 2, true, true);
        FilledMapItem.renderBiomePreviewMap(level, map);
        CompoundNBT mark = new CompoundNBT();
        mark.putString("id", "+");
        mark.putByte("type", MapDecoration.Type.RED_X.getIcon());
        mark.putDouble("x", place.getX());
        mark.putDouble("z", place.getZ());
        mark.putDouble("rot", this.turn * 22.5D);
        ListNBT marks = new ListNBT();
        marks.add(mark);
        map.getOrCreateTag().put("Decorations", marks);
        map.getOrCreateTagElement("display").putInt("MapColor", this.color);
        map.setHoverName(new TranslationTextComponent("filled_map.onetwentyone." + this.id()));
        return map;
    }
}
