package fr.frostbreker.onetwentyone.common.gen;

import net.minecraft.block.BlockLeaves;
import net.minecraft.block.BlockOldLeaf;
import net.minecraft.block.BlockOldLog;
import net.minecraft.block.BlockPlanks;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.world.gen.feature.WorldGenAbstractTree;
import net.minecraft.world.gen.feature.WorldGenBigMushroom;
import net.minecraft.world.gen.feature.WorldGenBigTree;
import net.minecraft.world.gen.feature.WorldGenBirchTree;
import net.minecraft.world.gen.feature.WorldGenMegaJungle;
import net.minecraft.world.gen.feature.WorldGenMegaPineTree;
import net.minecraft.world.gen.feature.WorldGenSavannaTree;
import net.minecraft.world.gen.feature.WorldGenShrub;
import net.minecraft.world.gen.feature.WorldGenTaiga1;
import net.minecraft.world.gen.feature.WorldGenTaiga2;
import net.minecraft.world.gen.feature.WorldGenTrees;

import java.util.Random;
import java.util.function.Function;

/** Vanilla features named by the mod's files, as this version makes them. */
final class VanillaFeatures {
    private static final IBlockState JUNGLE_LOG = Blocks.LOG.getDefaultState().withProperty(BlockOldLog.VARIANT, BlockPlanks.EnumType.JUNGLE);
    private static final IBlockState JUNGLE_LEAVES = leaves(BlockPlanks.EnumType.JUNGLE);

    private VanillaFeatures() {
    }

    private static IBlockState leaves(BlockPlanks.EnumType wood) {
        return Blocks.LEAVES.getDefaultState().withProperty(BlockOldLeaf.VARIANT, wood).withProperty(BlockLeaves.CHECK_DECAY, false);
    }

    private static GenFeature.Configured tree(Function<Random, WorldGenAbstractTree> kind) {
        return (level, random, pos, biome) -> {
            WorldGenAbstractTree tree = kind.apply(random);
            tree.setDecorationDefaults();
            if (!tree.generate(level, random, pos)) {
                return false;
            }
            tree.generateSaplings(level, random, pos);
            return true;
        };
    }

    static GenFeature.Configured configured(String id) {
        String name = id.substring(id.indexOf(':') + 1);
        if (name.startsWith("fancy_oak")) {
            return tree(random -> new WorldGenBigTree(false));
        }
        if (name.startsWith("super_birch")) {
            return tree(random -> new WorldGenBirchTree(false, true));
        }
        if (name.startsWith("birch")) {
            return tree(random -> new WorldGenBirchTree(false, false));
        }
        if (name.startsWith("oak")) {
            return tree(random -> new WorldGenTrees(false));
        }
        return switch (name) {
            case "spruce_checked" -> tree(random -> new WorldGenTaiga2(false));
            case "pine_checked" -> tree(random -> new WorldGenTaiga1());
            case "mega_spruce_checked" -> tree(random -> new WorldGenMegaPineTree(false, true));
            case "mega_pine_checked" -> tree(random -> new WorldGenMegaPineTree(false, false));
            case "acacia_checked" -> tree(random -> new WorldGenSavannaTree(false));
            case "jungle_tree" -> tree(random -> new WorldGenTrees(false, 4 + random.nextInt(7), JUNGLE_LOG, JUNGLE_LEAVES, true));
            case "jungle_bush" -> tree(random -> new WorldGenShrub(JUNGLE_LOG, leaves(BlockPlanks.EnumType.OAK)));
            case "mega_jungle_tree_checked" -> tree(random -> new WorldGenMegaJungle(false, 10, 20, JUNGLE_LOG, JUNGLE_LEAVES));
            case "huge_brown_mushroom" -> (level, random, pos, biome) -> new WorldGenBigMushroom(Blocks.BROWN_MUSHROOM_BLOCK).generate(level, random, pos);
            case "huge_red_mushroom" -> (level, random, pos, biome) -> new WorldGenBigMushroom(Blocks.RED_MUSHROOM_BLOCK).generate(level, random, pos);
            default -> throw new IllegalStateException("Unknown vanilla feature " + id);
        };
    }

    static PlacedFeature placed(String id) {
        return PlacedFeature.of(configured(id));
    }
}
