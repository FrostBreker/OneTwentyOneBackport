package fr.frostbreker.onetwentyone.garden.worldgen;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.common.worldgen.ModWorldGen;
import fr.frostbreker.onetwentyone.garden.PaleGarden;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.structure.WoodlandMansion;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.BiomeManager;
import net.minecraftforge.common.util.EnumHelper;
import net.minecraftforge.fml.relauncher.ReflectionHelper;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** The pale garden: a dark forest without color nor animals. */
public final class PaleGardenBiome extends Biome {
    /** The placed features that only this biome has, in their order. */
    private static final String[] FEATURES = {"pale_garden_vegetation", "pale_moss_patch", "pale_garden_flowers", "flower_pale_garden"};

    public PaleGardenBiome() {
        super(new BiomeProperties("Pale Garden").setBaseHeight(0.1F).setHeightVariation(0.2F).setTemperature(0.7F).setRainfall(0.8F).setWaterColor(7768221));
        this.decorator.treesPerChunk = -999;
        this.decorator.flowersPerChunk = 0;
        this.decorator.grassPerChunk = 2;
        this.spawnableCreatureList.clear();
        this.spawnableWaterCreatureList.clear();
    }

    @Override
    public int getGrassColorAtPos(BlockPos pos) {
        return this.getModdedBiomeGrassColor(7832178);
    }

    @Override
    public int getFoliageColorAtPos(BlockPos pos) {
        return this.getModdedBiomeFoliageColor(8883574);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public int getSkyColorByTemp(float temperature) {
        return 12171705;
    }

    /** Beside the dark forest, but much less common. */
    public static void addToOverworld() {
        Biome biome = PaleGarden.BIOME.get();
        BiomeDictionary.addTypes(biome, BiomeDictionary.Type.FOREST, BiomeDictionary.Type.SPOOKY, BiomeDictionary.Type.DENSE);
        if (!PaleGarden.isEnabled()) {
            return;
        }
        BiomeManager.addBiome(BiomeManager.BiomeType.WARM, new BiomeManager.BiomeEntry(biome, 3));
        BiomeManager.addStrongholdBiome(biome);
        List<Biome> mansions = new ArrayList<>(WoodlandMansion.ALLOWED_BIOMES);
        mansions.add(biome);
        try {
            Field field = ReflectionHelper.findField(WoodlandMansion.class, "ALLOWED_BIOMES", "field_191072_a");
            EnumHelper.setFailsafeFieldValue(field, null, mansions);
        } catch (Exception failure) {
            OneTwentyOneMod.LOGGER.warn("No mansions in the pale garden", failure);
        }
    }

    public static void plants(World level, Random random, BlockPos start) {
        ModWorldGen.run(level, random, start, (world, pos) -> world.getBiome(pos) == PaleGarden.BIOME.get(), FEATURES);
    }
}
