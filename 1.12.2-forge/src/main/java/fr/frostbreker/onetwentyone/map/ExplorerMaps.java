package fr.frostbreker.onetwentyone.map;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.common.compat.C;
import fr.frostbreker.onetwentyone.init.ModStructures;
import net.minecraft.entity.Entity;
import net.minecraft.init.Items;
import net.minecraft.item.ItemMap;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.village.MerchantRecipe;
import net.minecraft.world.WorldServer;
import net.minecraft.world.storage.MapDecoration;

import javax.annotation.Nullable;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/** The maps to structures that the game does not sell yet. The marks of a map are a closed list, so a mark of the mod is a red cross with a turn of its own. */
public enum ExplorerMaps {
    VILLAGE_DESERT(1, "desert_village", ExplorerMaps.GRAY, StructureFinder.Kind.VILLAGE, "desert"),
    VILLAGE_PLAINS(2, "plains_village", ExplorerMaps.GRAY, StructureFinder.Kind.VILLAGE, "plains"),
    VILLAGE_SAVANNA(3, "savanna_village", ExplorerMaps.GRAY, StructureFinder.Kind.VILLAGE, "savanna"),
    TRIAL_CHAMBERS(4, "trial_chambers", 0xC26B4C, null),
    /** Only a mod can put villages in the snow. */
    VILLAGE_SNOWY(5, "snowy_village", ExplorerMaps.GRAY, StructureFinder.Kind.VILLAGE, "ice_flats"),
    VILLAGE_TAIGA(6, "taiga_village", ExplorerMaps.GRAY, StructureFinder.Kind.VILLAGE, "taiga"),
    EXPLORER_JUNGLE(7, "jungle_temple", ExplorerMaps.GRAY, StructureFinder.Kind.TEMPLE, "jungle", "jungle_hills"),
    EXPLORER_SWAMP(9, "swamp_hut", ExplorerMaps.GRAY, StructureFinder.Kind.TEMPLE, "swampland");

    private static final int GRAY = 0x999999;
    private final int turn;
    private final int color;
    private final ResourceLocation texture;
    private final StructureFinder.Kind structure;
    private final Set<ResourceLocation> biomes = new HashSet<>();

    ExplorerMaps(int turn, String texture, int color, @Nullable StructureFinder.Kind structure, String... biomes) {
        this.turn = turn;
        this.color = color;
        this.texture = OneTwentyOneMod.id("textures/map/" + texture + ".png");
        this.structure = structure;
        for (String biome : biomes) {
            this.biomes.add(new ResourceLocation(biome));
        }
    }

    private String id() {
        return this.name().toLowerCase(Locale.ROOT);
    }

    /** The kind of map that such a mark belongs to, null for the marks of the game. */
    @Nullable
    public static ExplorerMaps byMark(MapDecoration mark) {
        if (mark.getType() == MapDecoration.Type.TARGET_X) {
            for (ExplorerMaps map : values()) {
                if (map.turn == mark.getRotation()) {
                    return map;
                }
            }
        }
        return null;
    }

    public ResourceLocation texture() {
        return this.texture;
    }

    /** The offer of a map for emeralds and a compass, null when there is no such place in reach. */
    @Nullable
    public MerchantRecipe offer(Entity trader, int emeralds) {
        if (!(trader.world instanceof WorldServer level)) {
            return null;
        }
        BlockPos place = this.find(level, trader.getPosition());
        return place == null ? null : new MerchantRecipe(new ItemStack(Items.EMERALD, emeralds), new ItemStack(Items.COMPASS), this.create(level, place), 0, 12);
    }

    @Nullable
    public BlockPos find(WorldServer level, BlockPos from) {
        return this.structure == null ? ModStructures.nearest(level, from, true) : StructureFinder.findNew(level, this.structure, this.biomes, from);
    }

    public ItemStack create(WorldServer level, BlockPos place) {
        ItemStack map = ItemMap.setupNewMap(level, place.getX(), place.getZ(), (byte) 2, true, true);
        ItemMap.renderBiomePreviewMap(level, map);
        NBTTagCompound mark = new NBTTagCompound();
        mark.setString("id", "+");
        mark.setByte("type", MapDecoration.Type.TARGET_X.getIcon());
        mark.setDouble("x", place.getX());
        mark.setDouble("z", place.getZ());
        mark.setDouble("rot", this.turn * 22.5D);
        NBTTagList marks = new NBTTagList();
        marks.appendTag(mark);
        C.getOrCreateTag(map).setTag("Decorations", marks);
        map.getOrCreateSubCompound("display").setInteger("MapColor", this.color);
        map.setTranslatableName("filled_map.onetwentyone." + this.id());
        return map;
    }
}
