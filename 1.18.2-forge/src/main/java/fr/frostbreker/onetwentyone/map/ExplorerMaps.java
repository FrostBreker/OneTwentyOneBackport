package fr.frostbreker.onetwentyone.map;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.levelgen.feature.ConfiguredStructureFeature;
import net.minecraft.world.level.saveddata.maps.MapDecoration;

import java.util.Locale;
import java.util.Random;

/**
 * The maps to structures that 1.20.1 does not know. The kinds of marks of 1.20.1 are a closed list, so that a mark
 * of the mod is a red cross with a turn of its own.
 */
public enum ExplorerMaps {
    VILLAGE_DESERT(1, "desert_village", ExplorerMaps.GRAY),
    VILLAGE_PLAINS(2, "plains_village", ExplorerMaps.GRAY),
    VILLAGE_SAVANNA(3, "savanna_village", ExplorerMaps.GRAY),
    TRIAL_CHAMBERS(4, "trial_chambers", 0xC26B4C),
    VILLAGE_SNOWY(5, "snowy_village", ExplorerMaps.GRAY),
    VILLAGE_TAIGA(6, "taiga_village", ExplorerMaps.GRAY),
    EXPLORER_JUNGLE(7, "jungle_temple", ExplorerMaps.GRAY),
    EXPLORER_SWAMP(9, "swamp_hut", ExplorerMaps.GRAY);

    private static final int GRAY = 0x999999;
    private static final int SEARCH_RADIUS = 100;
    private final int turn;
    private final int color;
    private final ResourceLocation texture;
    private final TagKey<ConfiguredStructureFeature<?, ?>> destinations;

    ExplorerMaps(int turn, String texture, int color) {
        this.turn = turn;
        this.color = color;
        this.texture = OneTwentyOneMod.id("textures/map/" + texture + ".png");
        this.destinations = TagKey.create(Registry.CONFIGURED_STRUCTURE_FEATURE_REGISTRY, OneTwentyOneMod.id("on_" + this.id() + "_maps"));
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

    public VillagerTrades.ItemListing trade(int emeralds, int experience) {
        return (trader, random) -> this.offer(trader, random, emeralds, experience);
    }

    private MerchantOffer offer(Entity trader, Random random, int emeralds, int experience) {
        if (!(trader.level instanceof ServerLevel level)) {
            return null;
        }
        BlockPos place = level.findNearestMapFeature(this.destinations, trader.blockPosition(), SEARCH_RADIUS, true);
        return place == null ? null : new MerchantOffer(new ItemStack(Items.EMERALD, emeralds), new ItemStack(Items.COMPASS), this.create(level, place), 12, experience, 0.2F);
    }

    public ItemStack create(ServerLevel level, BlockPos place) {
        ItemStack map = MapItem.create(level, place.getX(), place.getZ(), (byte) 2, true, true);
        MapItem.renderBiomePreviewMap(level, map);
        CompoundTag mark = new CompoundTag();
        mark.putString("id", "+");
        mark.putByte("type", MapDecoration.Type.RED_X.getIcon());
        mark.putDouble("x", place.getX());
        mark.putDouble("z", place.getZ());
        mark.putDouble("rot", this.turn * 22.5D);
        ListTag marks = new ListTag();
        marks.add(mark);
        map.getOrCreateTag().put("Decorations", marks);
        map.getOrCreateTagElement("display").putInt("MapColor", this.color);
        map.setHoverName(new TranslatableComponent("filled_map.onetwentyone." + this.id()));
        return map;
    }
}
